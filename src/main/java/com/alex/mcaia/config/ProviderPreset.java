package com.alex.mcaia.config;

public enum ProviderPreset {
    ALIYUN_CODING("阿里云 Coding", "https://coding.dashscope.aliyuncs.com/v1", true),
    OPENAI("OpenAI", "https://api.openai.com/v1", true),
    OPENROUTER("OpenRouter", "https://openrouter.ai/api/v1", true),
    OLLAMA("Ollama", "http://127.0.0.1:11434/v1", false),
    CUSTOM("自定义", "", false);

    private final String displayName;
    private final String defaultBaseUrl;
    private final boolean apiKeyRecommended;

    ProviderPreset(String displayName, String defaultBaseUrl, boolean apiKeyRecommended) {
        this.displayName = displayName;
        this.defaultBaseUrl = defaultBaseUrl;
        this.apiKeyRecommended = apiKeyRecommended;
    }

    public String displayName() {
        return displayName;
    }

    public String defaultBaseUrl() {
        return defaultBaseUrl;
    }

    public boolean apiKeyRecommended() {
        return apiKeyRecommended;
    }

    public static ProviderPreset fromStoredValue(String value) {
        if (value == null || value.isBlank()) {
            return ALIYUN_CODING;
        }

        for (ProviderPreset preset : values()) {
            if (preset.name().equalsIgnoreCase(value.trim())) {
                return preset;
            }
        }
        return ALIYUN_CODING;
    }
}
