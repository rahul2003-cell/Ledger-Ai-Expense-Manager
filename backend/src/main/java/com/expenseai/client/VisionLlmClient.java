package com.expenseai.client;

/**
 * Separate, narrower interface for image-understanding calls (receipt
 * scanning). Kept apart from the plain-text LlmClient so a provider that
 * only supports text can still be used everywhere else in the app.
 */
public interface VisionLlmClient {
    String completeWithImage(String systemPrompt, String userPrompt, String base64Image, String mimeType);
    boolean isAvailable();
}
