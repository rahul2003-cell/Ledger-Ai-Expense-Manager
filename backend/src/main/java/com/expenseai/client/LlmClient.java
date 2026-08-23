package com.expenseai.client;

public interface LlmClient {
    String complete(String systemPrompt, String userPrompt);
    boolean isAvailable();
}
