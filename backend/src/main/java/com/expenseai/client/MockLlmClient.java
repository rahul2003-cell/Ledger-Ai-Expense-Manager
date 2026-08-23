package com.expenseai.client;

import org.springframework.stereotype.Component;

/** Offline fallback used automatically when no LLM API key is configured. */
@Component
public class MockLlmClient implements LlmClient {

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public String complete(String systemPrompt, String userPrompt) {
        return "";
    }
}
