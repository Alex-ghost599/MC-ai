package com.alex.mcaia.config;

public record RuntimeConfig(
        boolean enabled,
        String baseUrl,
        String model,
        int connectTimeoutMs,
        int requestTimeoutMs,
        double temperature,
        int maxTokens,
        boolean debug,
        boolean allowConcurrentRequest,
        String apiKey,
        String apiKeySource,
        String systemPrompt
) {
    public boolean hasApiKey() {
        return !apiKey.isBlank();
    }
}
