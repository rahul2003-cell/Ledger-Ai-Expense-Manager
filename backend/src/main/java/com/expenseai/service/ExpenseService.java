package com.expenseai.service;

import com.expenseai.client.OpenAiLlmClient;
import com.expenseai.dto.ExpenseRequest;
import com.expenseai.dto.ExpenseResponse;
import com.expenseai.dto.ReceiptExtractResponse;
import com.expenseai.dto.SummaryResponse;
import com.expenseai.entity.Expense;
import com.expenseai.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private static final Logger log = LoggerFactory.getLogger(ExpenseService.class);

    private final ExpenseRepository expenseRepository;
    private final CategoryDictionary categoryDictionary;
    private final OpenAiLlmClient openAiLlmClient;

    public ExpenseResponse create(ExpenseRequest request) {
        Expense expense = new Expense();
        expense.setVendor(request.getVendor());
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());

        if (StringUtils.hasText(request.getCategory())) {
            expense.setCategory(request.getCategory());
            expense.setAiCategorized(false);
        } else {
            String category = categorize(request.getVendor(), request.getDescription());
            expense.setCategory(category);
            expense.setAiCategorized(true);
        }

        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    private String categorize(String vendor, String description) {
        if (openAiLlmClient.isAvailable()) {
            try {
                String system = "Classify this business expense into EXACTLY one of these categories: " +
                        String.join(", ", CategoryDictionary.CATEGORIES) +
                        ". Respond with only the category name, nothing else.";
                String result = openAiLlmClient.complete(system, "Vendor: " + vendor + ". Description: " + description);
                String cleaned = result.trim();
                for (String c : CategoryDictionary.CATEGORIES) {
                    if (c.equalsIgnoreCase(cleaned)) return c;
                }
            } catch (Exception e) {
                log.warn("AI categorization failed, using keyword rules: {}", e.getMessage());
            }
        }
        return categoryDictionary.categorize(vendor, description);
    }

    public List<ExpenseResponse> getAll() {
        return expenseRepository.findAllByOrderByExpenseDateDesc().stream()
                .map(ExpenseResponse::from).collect(Collectors.toList());
    }

    public List<SummaryResponse> categoryBreakdown() {
        List<Expense> all = expenseRepository.findAll();
        Map<String, SummaryResponse> byCategory = new LinkedHashMap<>();
        for (Expense e : all) {
            byCategory.compute(e.getCategory(), (k, existing) -> {
                if (existing == null) {
                    return new SummaryResponse(k, e.getAmount(), 1);
                }
                existing.setTotal(existing.getTotal().add(e.getAmount()));
                existing.setCount(existing.getCount() + 1);
                return existing;
            });
        }
        return byCategory.values().stream()
                .sorted((a, b) -> b.getTotal().compareTo(a.getTotal()))
                .collect(Collectors.toList());
    }

    /**
     * AI vision-based receipt extraction — sends the uploaded image straight
     * to the LLM's vision endpoint (no native OCR binary needed). Falls back
     * to a clear "enter manually" response when no API key is configured.
     */
    public ReceiptExtractResponse extractFromReceipt(MultipartFile file) throws IOException {
        if (!openAiLlmClient.isAvailable()) {
            return new ReceiptExtractResponse(false, null, null, null, null,
                    "AI receipt scanning needs an LLM API key configured (AI_API_KEY). Enter the details manually below.");
        }

        try {
            String base64 = Base64.getEncoder().encodeToString(file.getBytes());
            String mimeType = file.getContentType() != null ? file.getContentType() : "image/jpeg";

            String system = "You are a receipt-scanning assistant. Read the receipt image and respond with " +
                    "EXACTLY this format, nothing else:\n" +
                    "vendor: <business name>\n" +
                    "amount: <total amount, numbers only, no currency symbol>\n" +
                    "date: <YYYY-MM-DD, your best guess if unclear>\n" +
                    "category: <one of " + String.join(", ", CategoryDictionary.CATEGORIES) + ">";

            String raw = openAiLlmClient.completeWithImage(system, "Extract the expense details from this receipt.",
                    base64, mimeType);

            return parseReceiptOutput(raw);
        } catch (Exception e) {
            log.warn("Receipt vision extraction failed: {}", e.getMessage());
            return new ReceiptExtractResponse(false, null, null, null, null,
                    "Couldn't read that receipt automatically. Enter the details manually below.");
        }
    }

    private ReceiptExtractResponse parseReceiptOutput(String raw) {
        String vendor = null, dateStr = null, category = null;
        BigDecimal amount = null;

        for (String line : raw.split("\n")) {
            String l = line.trim();
            String lower = l.toLowerCase();
            if (lower.startsWith("vendor:")) vendor = l.substring(l.indexOf(':') + 1).trim();
            else if (lower.startsWith("amount:")) {
                String numeric = l.substring(l.indexOf(':') + 1).replaceAll("[^0-9.]", "").trim();
                try {
                    amount = new BigDecimal(numeric);
                } catch (Exception ignored) {}
            } else if (lower.startsWith("date:")) dateStr = l.substring(l.indexOf(':') + 1).trim();
            else if (lower.startsWith("category:")) category = l.substring(l.indexOf(':') + 1).trim();
        }

        if (vendor == null || amount == null) {
            return new ReceiptExtractResponse(false, null, null, null, null,
                    "Could not confidently read this receipt. Enter the details manually below.");
        }

        try {
            LocalDate.parse(dateStr);
        } catch (Exception e) {
            dateStr = LocalDate.now().toString();
        }

        return new ReceiptExtractResponse(true, vendor, amount, category, dateStr, "Extracted successfully.");
    }
}
