package com.expenseai.service;

import com.expenseai.client.OpenAiLlmClient;
import com.expenseai.dto.ChatRequest;
import com.expenseai.dto.ChatResponse;
import com.expenseai.dto.ExpenseResponse;
import com.expenseai.entity.ChatMessage;
import com.expenseai.entity.Expense;
import com.expenseai.repository.ChatMessageRepository;
import com.expenseai.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Translates a natural-language spend question into a deterministic
 * database query, then phrases the answer back in natural language. This is
 * the "function calling" pattern in miniature: the LLM's only job is to
 * decide WHICH query to run (as structured JSON), never to invent numbers
 * itself — every dollar figure in the reply comes straight from MySQL.
 */
@Service
@RequiredArgsConstructor
public class ChatQueryService {

    private static final Logger log = LoggerFactory.getLogger(ChatQueryService.class);

    private final ExpenseRepository expenseRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final OpenAiLlmClient openAiLlmClient;

    public ChatResponse ask(ChatRequest request) {
        saveMessage("user", request.getMessage());

        QueryIntent intent = openAiLlmClient.isAvailable()
                ? parseIntentWithAi(request.getMessage())
                : parseIntentHeuristically(request.getMessage());

        LocalDate start = intent.year != null && intent.month != null
                ? LocalDate.of(intent.year, intent.month, 1)
                : LocalDate.now().withDayOfMonth(1).minusMonths(intent.monthsBack);
        LocalDate end = start.plusMonths(1).minusDays(1);

        List<Expense> matches = intent.category != null
                ? expenseRepository.findByCategoryIgnoreCaseAndExpenseDateBetween(intent.category, start, end)
                : expenseRepository.findByExpenseDateBetweenOrderByExpenseDateDesc(start, end);

        BigDecimal total = matches.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        String monthLabel = start.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + start.getYear();
        String categoryLabel = intent.category != null ? intent.category : "all categories";

        String reply;
        if (matches.isEmpty()) {
            reply = String.format("No expenses found for %s in %s.", categoryLabel, monthLabel);
        } else {
            reply = String.format("You spent $%,.2f on %s in %s across %d transaction%s.",
                    total, categoryLabel, monthLabel, matches.size(), matches.size() == 1 ? "" : "s");
        }

        saveMessage("assistant", reply);

        List<ExpenseResponse> responses = matches.stream().map(ExpenseResponse::from).collect(Collectors.toList());
        return new ChatResponse(reply, total, responses);
    }

    private void saveMessage(String role, String content) {
        ChatMessage m = new ChatMessage();
        m.setRole(role);
        m.setContent(content);
        chatMessageRepository.save(m);
    }

    private QueryIntent parseIntentWithAi(String message) {
        try {
            String system = "Extract a spend query from the user's message. Respond with EXACTLY this format:\n" +
                    "category: <one of Travel, Meals, Software, Supplies, Utilities, Marketing, Other, or ALL>\n" +
                    "month: <full month name, or CURRENT if not specified>\n" +
                    "year: <4 digit year, or CURRENT if not specified>\n" +
                    "Current date context: " + LocalDate.now();
            String raw = openAiLlmClient.complete(system, message);
            return parseIntentOutput(raw);
        } catch (Exception e) {
            log.warn("AI intent parsing failed, using heuristics: {}", e.getMessage());
            return parseIntentHeuristically(message);
        }
    }

    private QueryIntent parseIntentOutput(String raw) {
        QueryIntent intent = new QueryIntent();
        LocalDate now = LocalDate.now();
        intent.year = now.getYear();
        intent.month = now.getMonthValue();

        for (String line : raw.split("\n")) {
            String l = line.trim();
            String lower = l.toLowerCase();
            if (lower.startsWith("category:")) {
                String cat = l.substring(l.indexOf(':') + 1).trim();
                intent.category = cat.equalsIgnoreCase("ALL") ? null : cat;
            } else if (lower.startsWith("month:")) {
                String m = l.substring(l.indexOf(':') + 1).trim();
                if (!m.equalsIgnoreCase("CURRENT")) {
                    intent.month = monthNumberFromName(m, now.getMonthValue());
                }
            } else if (lower.startsWith("year:")) {
                String y = l.substring(l.indexOf(':') + 1).trim();
                if (!y.equalsIgnoreCase("CURRENT")) {
                    try { intent.year = Integer.parseInt(y); } catch (Exception ignored) {}
                }
            }
        }
        return intent;
    }

    /** Offline fallback: simple keyword matching for month names and category names. */
    private QueryIntent parseIntentHeuristically(String message) {
        String lower = message.toLowerCase();
        QueryIntent intent = new QueryIntent();
        LocalDate now = LocalDate.now();
        intent.year = now.getYear();
        intent.month = now.getMonthValue();

        for (Month m : Month.values()) {
            String name = m.getDisplayName(TextStyle.FULL, Locale.ENGLISH).toLowerCase();
            if (lower.contains(name)) {
                intent.month = m.getValue();
                break;
            }
        }
        if (lower.contains("last month")) {
            intent.monthsBack = 1;
            intent.month = null;
        }

        for (String category : new String[]{"Travel", "Meals", "Software", "Supplies", "Utilities", "Marketing", "Other"}) {
            if (lower.contains(category.toLowerCase())) {
                intent.category = category;
                break;
            }
        }
        return intent;
    }

    private int monthNumberFromName(String name, int fallback) {
        for (Month m : Month.values()) {
            if (m.getDisplayName(TextStyle.FULL, Locale.ENGLISH).equalsIgnoreCase(name.trim())) {
                return m.getValue();
            }
        }
        return fallback;
    }

    private static class QueryIntent {
        String category;
        Integer month;
        Integer year;
        int monthsBack = 0;
    }
}
