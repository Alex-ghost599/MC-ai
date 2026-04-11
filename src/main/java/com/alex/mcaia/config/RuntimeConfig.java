package com.alex.mcaia.config;

public record RuntimeConfig(
        boolean enabled,
        ProviderPreset providerPreset,
        String baseUrl,
        String model,
        int connectTimeoutMs,
        int requestTimeoutMs,
        double temperature,
        int maxTokens,
        double topP,
        double presencePenalty,
        double frequencyPenalty,
        Integer seed,
        boolean debug,
        boolean allowConcurrentRequest,
        String effectiveApiKey,
        String apiKeySource,
        String systemPrompt,
        boolean toolsEnabled,
        ToolChoiceMode toolChoiceMode,
        boolean includePlayerIdentity,
        boolean includeDimension,
        boolean includePosition,
        boolean includeVitals,
        boolean includeEquipment,
        boolean includeTarget,
        int contextMaxChars
) {
    public boolean hasEffectiveApiKey() {
        return !effectiveApiKey.isBlank();
    }

    public String chatCompletionsUrl() {
        return baseUrl + "/chat/completions";
    }

    public String modelsUrl() {
        return baseUrl + "/models";
    }

    public String maskedApiKeyTail() {
        if (!hasEffectiveApiKey()) {
            return "(未配置)";
        }
        if (effectiveApiKey.length() <= 4) {
            return "****";
        }
        return "****" + effectiveApiKey.substring(effectiveApiKey.length() - 4);
    }

    public String contextSummary() {
        StringBuilder builder = new StringBuilder();
        appendContextFlag(builder, includePlayerIdentity, "player");
        appendContextFlag(builder, includeDimension, "dimension");
        appendContextFlag(builder, includePosition, "position");
        appendContextFlag(builder, includeVitals, "vitals");
        appendContextFlag(builder, includeEquipment, "equipment");
        appendContextFlag(builder, includeTarget, "target");
        if (builder.isEmpty()) {
            builder.append("none");
        }
        builder.append(" / maxChars=").append(contextMaxChars);
        return builder.toString();
    }

    private static void appendContextFlag(StringBuilder builder, boolean enabled, String name) {
        if (!enabled) {
            return;
        }
        if (!builder.isEmpty()) {
            builder.append(',');
        }
        builder.append(name);
    }
}
