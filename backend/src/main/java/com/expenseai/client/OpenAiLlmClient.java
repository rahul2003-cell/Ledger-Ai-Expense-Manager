package com.expenseai.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Calls any OpenAI-compatible Chat Completions endpoint — both for plain
 * text prompts (LlmClient) and for image+text prompts using the standard
 * OpenAI vision message format (VisionLlmClient). No native OCR binary
 * required: the receipt image is sent straight to the model as base64.
 */
@Component
public class OpenAiLlmClient implements LlmClient, VisionLlmClient {

    @Value("${ai.provider.api-key:}")
    private String apiKey;

    @Value("${ai.provider.base-url:https://api.openai.com/v1/chat/completions}")
    private String baseUrl;

    @Value("${ai.provider.model:gpt-4o-mini}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public boolean isAvailable() {
        return StringUtils.hasText(apiKey);
    }

    @Override
    public String complete(String systemPrompt, String userPrompt) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(textMessage("system", systemPrompt));
        messages.add(textMessage("user", userPrompt));
        return call(messages);
    }

    @Override
    public String completeWithImage(String systemPrompt, String userPrompt, String base64Image, String mimeType) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(textMessage("system", systemPrompt));

        List<Object> content = new ArrayList<>();
        Map<String, Object> textPart = new HashMap<>();
        textPart.put("type", "text");
        textPart.put("text", userPrompt);
        content.add(textPart);

        Map<String, Object> imagePart = new HashMap<>();
        imagePart.put("type", "image_url");
        Map<String, String> imageUrl = new HashMap<>();
        imageUrl.put("url", "data:" + mimeType + ";base64," + base64Image);
        imagePart.put("image_url", imageUrl);
        content.add(imagePart);

        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", content);
        messages.add(userMessage);

        return call(messages);
    }

    private Map<String, Object> textMessage(String role, String text) {
        Map<String, Object> m = new HashMap<>();
        m.put("role", role);
        m.put("content", text);
        return m;
    }

    private String call(List<Map<String, Object>> messages) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("temperature", 0.2);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            JsonNode response = restTemplate.postForObject(baseUrl, entity, JsonNode.class);
            if (response != null && response.has("choices")) {
                return response.get("choices").get(0).get("message").get("content").asText();
            }
        } catch (Exception e) {
            throw new RuntimeException("LLM provider call failed: " + e.getMessage(), e);
        }
        throw new RuntimeException("LLM provider returned an unexpected response");
    }
}
