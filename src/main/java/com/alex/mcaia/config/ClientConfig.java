package com.alex.mcaia.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final String DEFAULT_BASE_URL = "https://coding.dashscope.aliyuncs.com/v1/chat/completions";
    public static final String DEFAULT_MODEL = "qwen-plus";
    public static final String DEFAULT_SYSTEM_PROMPT = """
            你是 Minecraft 整合包新手辅助助手。
            你的回答必须简短、直接、可执行。
            优先回答“现在该做什么”。
            如果信息不足，明确说出缺少什么。
            不要编造整合包专属配方、掉落或任务要求。
            如果涉及风险较高的战斗、探索或资源投入，请先给出是否建议现在进行的判断。
            回答尽量控制在 5 行以内。
            """;

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Whether the AI assistant is enabled.")
            .define("enabled", true);

    public static final ForgeConfigSpec.ConfigValue<String> BASE_URL = BUILDER
            .comment("OpenAI-compatible chat completions endpoint.")
            .define("baseUrl", DEFAULT_BASE_URL);

    public static final ForgeConfigSpec.ConfigValue<String> MODEL = BUILDER
            .comment("Model name sent to the OpenAI-compatible backend.")
            .define("model", DEFAULT_MODEL);

    public static final ForgeConfigSpec.IntValue CONNECT_TIMEOUT_MS = BUILDER
            .comment("Connect timeout in milliseconds.")
            .defineInRange("connectTimeoutMs", 3_000, 500, 60_000);

    public static final ForgeConfigSpec.IntValue REQUEST_TIMEOUT_MS = BUILDER
            .comment("Request timeout in milliseconds.")
            .defineInRange("requestTimeoutMs", 20_000, 1_000, 120_000);

    public static final ForgeConfigSpec.DoubleValue TEMPERATURE = BUILDER
            .comment("Model temperature.")
            .defineInRange("temperature", 0.2D, 0.0D, 2.0D);

    public static final ForgeConfigSpec.IntValue MAX_TOKENS = BUILDER
            .comment("Maximum output tokens.")
            .defineInRange("maxTokens", 240, 32, 2_048);

    public static final ForgeConfigSpec.BooleanValue DEBUG = BUILDER
            .comment("Whether debug output is enabled.")
            .define("debug", false);

    public static final ForgeConfigSpec.BooleanValue ALLOW_CONCURRENT_REQUEST = BUILDER
            .comment("Whether multiple AI requests may run concurrently.")
            .define("allowConcurrentRequest", false);

    public static final ForgeConfigSpec.ConfigValue<String> API_KEY = BUILDER
            .comment("Optional API key stored locally. MCAIA_API_KEY overrides this value.")
            .define("apiKey", "");

    public static final ForgeConfigSpec.ConfigValue<String> SYSTEM_PROMPT = BUILDER
            .comment("System prompt sent to the AI backend.")
            .define("systemPrompt", DEFAULT_SYSTEM_PROMPT);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ClientConfig() {
    }

    public static RuntimeConfig snapshot() {
        ApiKeyResolution apiKeyResolution = resolveApiKey(System.getenv("MCAIA_API_KEY"), API_KEY.get());
        return new RuntimeConfig(
                ENABLED.get(),
                sanitizeText(BASE_URL.get(), DEFAULT_BASE_URL),
                sanitizeText(MODEL.get(), DEFAULT_MODEL),
                CONNECT_TIMEOUT_MS.get(),
                REQUEST_TIMEOUT_MS.get(),
                TEMPERATURE.get(),
                MAX_TOKENS.get(),
                DEBUG.get(),
                ALLOW_CONCURRENT_REQUEST.get(),
                apiKeyResolution.apiKey(),
                apiKeyResolution.source(),
                sanitizeText(SYSTEM_PROMPT.get(), DEFAULT_SYSTEM_PROMPT)
        );
    }

    static ApiKeyResolution resolveApiKey(String envApiKey, String configuredApiKey) {
        String envValue = trimToEmpty(envApiKey);
        if (!envValue.isEmpty()) {
            return new ApiKeyResolution(envValue, "环境变量 MCAIA_API_KEY");
        }

        String configuredValue = trimToEmpty(configuredApiKey);
        if (!configuredValue.isEmpty()) {
            return new ApiKeyResolution(configuredValue, "本地客户端配置");
        }

        return new ApiKeyResolution("", "未配置");
    }

    static String sanitizeText(String value, String fallback) {
        String sanitized = trimToEmpty(value);
        return sanitized.isEmpty() ? fallback : sanitized;
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    record ApiKeyResolution(String apiKey, String source) {
    }
}
