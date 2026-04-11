package com.alex.mcaia.config;

public final class ConfigFormData {
    public boolean enabled;
    public ProviderPreset providerPreset;
    public String baseUrl;
    public String model;
    public String localApiKey;
    public String connectTimeoutMs;
    public String requestTimeoutMs;
    public String temperature;
    public String maxTokens;
    public String topP;
    public String presencePenalty;
    public String frequencyPenalty;
    public String seed;
    public String systemPrompt;
    public boolean toolsEnabled;
    public ToolChoiceMode toolChoiceMode;
    public boolean includePlayerIdentity;
    public boolean includeDimension;
    public boolean includePosition;
    public boolean includeVitals;
    public boolean includeEquipment;
    public boolean includeTarget;
    public String contextMaxChars;
    public boolean debug;
    public boolean allowConcurrentRequest;

    private final String environmentApiKey;

    public ConfigFormData(String environmentApiKey) {
        this.environmentApiKey = environmentApiKey == null ? "" : environmentApiKey.trim();
    }

    public String effectiveApiKey() {
        if (!environmentApiKey.isBlank()) {
            return environmentApiKey;
        }
        return localApiKey == null ? "" : localApiKey.trim();
    }

    public boolean hasEnvironmentApiKey() {
        return !environmentApiKey.isBlank();
    }

    public String apiKeySourceLabel() {
        if (hasEnvironmentApiKey()) {
            return "环境变量覆盖";
        }
        return effectiveApiKey().isBlank() ? "未配置" : "本地配置";
    }

    public void applyPreset(ProviderPreset preset) {
        this.providerPreset = preset;
        if (preset != ProviderPreset.CUSTOM) {
            this.baseUrl = preset.defaultBaseUrl();
        }
    }

    public ConfigFormData copy() {
        ConfigFormData copy = new ConfigFormData(environmentApiKey);
        copy.enabled = enabled;
        copy.providerPreset = providerPreset;
        copy.baseUrl = baseUrl;
        copy.model = model;
        copy.localApiKey = localApiKey;
        copy.connectTimeoutMs = connectTimeoutMs;
        copy.requestTimeoutMs = requestTimeoutMs;
        copy.temperature = temperature;
        copy.maxTokens = maxTokens;
        copy.topP = topP;
        copy.presencePenalty = presencePenalty;
        copy.frequencyPenalty = frequencyPenalty;
        copy.seed = seed;
        copy.systemPrompt = systemPrompt;
        copy.toolsEnabled = toolsEnabled;
        copy.toolChoiceMode = toolChoiceMode;
        copy.includePlayerIdentity = includePlayerIdentity;
        copy.includeDimension = includeDimension;
        copy.includePosition = includePosition;
        copy.includeVitals = includeVitals;
        copy.includeEquipment = includeEquipment;
        copy.includeTarget = includeTarget;
        copy.contextMaxChars = contextMaxChars;
        copy.debug = debug;
        copy.allowConcurrentRequest = allowConcurrentRequest;
        return copy;
    }
}
