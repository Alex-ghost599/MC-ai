package com.alex.mcaia.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.net.URI;
import java.net.URISyntaxException;

public final class ClientConfig {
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

    private static final int DEFAULT_CONNECT_TIMEOUT_MS = 3_000;
    private static final int DEFAULT_REQUEST_TIMEOUT_MS = 20_000;
    private static final int DEFAULT_MAX_TOKENS = 240;
    private static final double DEFAULT_TEMPERATURE = 0.2D;
    private static final double DEFAULT_TOP_P = 1.0D;
    private static final double DEFAULT_PRESENCE_PENALTY = 0.0D;
    private static final double DEFAULT_FREQUENCY_PENALTY = 0.0D;
    private static final int DEFAULT_CONTEXT_MAX_CHARS = 1_200;

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ENABLED = BUILDER.define("enabled", true);
    public static final ForgeConfigSpec.ConfigValue<String> PROVIDER_PRESET = BUILDER.define("providerPreset", ProviderPreset.ALIYUN_CODING.name());
    public static final ForgeConfigSpec.ConfigValue<String> BASE_URL = BUILDER.define("baseUrl", ProviderPreset.ALIYUN_CODING.defaultBaseUrl());
    public static final ForgeConfigSpec.ConfigValue<String> MODEL = BUILDER.define("model", DEFAULT_MODEL);
    public static final ForgeConfigSpec.ConfigValue<String> API_KEY = BUILDER.define("apiKey", "");
    public static final ForgeConfigSpec.IntValue CONNECT_TIMEOUT_MS = BUILDER.defineInRange("connectTimeoutMs", DEFAULT_CONNECT_TIMEOUT_MS, 500, 60_000);
    public static final ForgeConfigSpec.IntValue REQUEST_TIMEOUT_MS = BUILDER.defineInRange("requestTimeoutMs", DEFAULT_REQUEST_TIMEOUT_MS, 1_000, 120_000);
    public static final ForgeConfigSpec.DoubleValue TEMPERATURE = BUILDER.defineInRange("temperature", DEFAULT_TEMPERATURE, 0.0D, 2.0D);
    public static final ForgeConfigSpec.IntValue MAX_TOKENS = BUILDER.defineInRange("maxTokens", DEFAULT_MAX_TOKENS, 32, 4_096);
    public static final ForgeConfigSpec.DoubleValue TOP_P = BUILDER.defineInRange("topP", DEFAULT_TOP_P, 0.0D, 1.0D);
    public static final ForgeConfigSpec.DoubleValue PRESENCE_PENALTY = BUILDER.defineInRange("presencePenalty", DEFAULT_PRESENCE_PENALTY, -2.0D, 2.0D);
    public static final ForgeConfigSpec.DoubleValue FREQUENCY_PENALTY = BUILDER.defineInRange("frequencyPenalty", DEFAULT_FREQUENCY_PENALTY, -2.0D, 2.0D);
    public static final ForgeConfigSpec.ConfigValue<String> SEED = BUILDER.define("seed", "");
    public static final ForgeConfigSpec.ConfigValue<String> SYSTEM_PROMPT = BUILDER.define("systemPrompt", DEFAULT_SYSTEM_PROMPT);
    public static final ForgeConfigSpec.BooleanValue TOOLS_ENABLED = BUILDER.define("toolsEnabled", false);
    public static final ForgeConfigSpec.ConfigValue<String> TOOL_CHOICE_MODE = BUILDER.define("toolChoiceMode", ToolChoiceMode.OFF.name());
    public static final ForgeConfigSpec.BooleanValue INCLUDE_PLAYER_IDENTITY = BUILDER.define("includePlayerIdentity", true);
    public static final ForgeConfigSpec.BooleanValue INCLUDE_DIMENSION = BUILDER.define("includeDimension", true);
    public static final ForgeConfigSpec.BooleanValue INCLUDE_POSITION = BUILDER.define("includePosition", true);
    public static final ForgeConfigSpec.BooleanValue INCLUDE_VITALS = BUILDER.define("includeVitals", true);
    public static final ForgeConfigSpec.BooleanValue INCLUDE_EQUIPMENT = BUILDER.define("includeEquipment", true);
    public static final ForgeConfigSpec.BooleanValue INCLUDE_TARGET = BUILDER.define("includeTarget", true);
    public static final ForgeConfigSpec.IntValue CONTEXT_MAX_CHARS = BUILDER.defineInRange("contextMaxChars", DEFAULT_CONTEXT_MAX_CHARS, 128, 8_192);
    public static final ForgeConfigSpec.BooleanValue DEBUG = BUILDER.define("debug", false);
    public static final ForgeConfigSpec.BooleanValue ALLOW_CONCURRENT_REQUEST = BUILDER.define("allowConcurrentRequest", false);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ClientConfig() {
    }

    public static RuntimeConfig snapshot() {
        ConfigFormData formData = currentFormData();
        return toRuntimeConfig(formData);
    }

    public static ConfigFormData currentFormData() {
        ConfigFormData formData = new ConfigFormData(System.getenv("MCAIA_API_KEY"));
        formData.enabled = ENABLED.get();
        formData.providerPreset = ProviderPreset.fromStoredValue(PROVIDER_PRESET.get());
        formData.baseUrl = normalizeBaseUrl(BASE_URL.get());
        formData.model = sanitizeText(MODEL.get(), DEFAULT_MODEL);
        formData.localApiKey = trimToEmpty(API_KEY.get());
        formData.connectTimeoutMs = Integer.toString(CONNECT_TIMEOUT_MS.get());
        formData.requestTimeoutMs = Integer.toString(REQUEST_TIMEOUT_MS.get());
        formData.temperature = Double.toString(TEMPERATURE.get());
        formData.maxTokens = Integer.toString(MAX_TOKENS.get());
        formData.topP = Double.toString(TOP_P.get());
        formData.presencePenalty = Double.toString(PRESENCE_PENALTY.get());
        formData.frequencyPenalty = Double.toString(FREQUENCY_PENALTY.get());
        formData.seed = trimToEmpty(SEED.get());
        formData.systemPrompt = sanitizeText(SYSTEM_PROMPT.get(), DEFAULT_SYSTEM_PROMPT);
        formData.toolsEnabled = TOOLS_ENABLED.get();
        formData.toolChoiceMode = ToolChoiceMode.fromStoredValue(TOOL_CHOICE_MODE.get());
        formData.includePlayerIdentity = INCLUDE_PLAYER_IDENTITY.get();
        formData.includeDimension = INCLUDE_DIMENSION.get();
        formData.includePosition = INCLUDE_POSITION.get();
        formData.includeVitals = INCLUDE_VITALS.get();
        formData.includeEquipment = INCLUDE_EQUIPMENT.get();
        formData.includeTarget = INCLUDE_TARGET.get();
        formData.contextMaxChars = Integer.toString(CONTEXT_MAX_CHARS.get());
        formData.debug = DEBUG.get();
        formData.allowConcurrentRequest = ALLOW_CONCURRENT_REQUEST.get();
        return formData;
    }

    public static ConfigFormData defaultFormData() {
        ConfigFormData formData = new ConfigFormData(System.getenv("MCAIA_API_KEY"));
        formData.enabled = true;
        formData.providerPreset = ProviderPreset.ALIYUN_CODING;
        formData.baseUrl = ProviderPreset.ALIYUN_CODING.defaultBaseUrl();
        formData.model = DEFAULT_MODEL;
        formData.localApiKey = "";
        formData.connectTimeoutMs = Integer.toString(DEFAULT_CONNECT_TIMEOUT_MS);
        formData.requestTimeoutMs = Integer.toString(DEFAULT_REQUEST_TIMEOUT_MS);
        formData.temperature = Double.toString(DEFAULT_TEMPERATURE);
        formData.maxTokens = Integer.toString(DEFAULT_MAX_TOKENS);
        formData.topP = Double.toString(DEFAULT_TOP_P);
        formData.presencePenalty = Double.toString(DEFAULT_PRESENCE_PENALTY);
        formData.frequencyPenalty = Double.toString(DEFAULT_FREQUENCY_PENALTY);
        formData.seed = "";
        formData.systemPrompt = DEFAULT_SYSTEM_PROMPT;
        formData.toolsEnabled = false;
        formData.toolChoiceMode = ToolChoiceMode.OFF;
        formData.includePlayerIdentity = true;
        formData.includeDimension = true;
        formData.includePosition = true;
        formData.includeVitals = true;
        formData.includeEquipment = true;
        formData.includeTarget = true;
        formData.contextMaxChars = Integer.toString(DEFAULT_CONTEXT_MAX_CHARS);
        formData.debug = false;
        formData.allowConcurrentRequest = false;
        return formData;
    }

    public static RuntimeConfig saveFormData(ConfigFormData formData) {
        RuntimeConfig runtimeConfig = toRuntimeConfig(formData);
        ENABLED.set(formData.enabled);
        PROVIDER_PRESET.set(formData.providerPreset.name());
        BASE_URL.set(runtimeConfig.baseUrl());
        MODEL.set(runtimeConfig.model());
        API_KEY.set(trimToEmpty(formData.localApiKey));
        CONNECT_TIMEOUT_MS.set(runtimeConfig.connectTimeoutMs());
        REQUEST_TIMEOUT_MS.set(runtimeConfig.requestTimeoutMs());
        TEMPERATURE.set(runtimeConfig.temperature());
        MAX_TOKENS.set(runtimeConfig.maxTokens());
        TOP_P.set(runtimeConfig.topP());
        PRESENCE_PENALTY.set(runtimeConfig.presencePenalty());
        FREQUENCY_PENALTY.set(runtimeConfig.frequencyPenalty());
        SEED.set(runtimeConfig.seed() == null ? "" : Integer.toString(runtimeConfig.seed()));
        SYSTEM_PROMPT.set(runtimeConfig.systemPrompt());
        TOOLS_ENABLED.set(runtimeConfig.toolsEnabled());
        TOOL_CHOICE_MODE.set(runtimeConfig.toolChoiceMode().name());
        INCLUDE_PLAYER_IDENTITY.set(runtimeConfig.includePlayerIdentity());
        INCLUDE_DIMENSION.set(runtimeConfig.includeDimension());
        INCLUDE_POSITION.set(runtimeConfig.includePosition());
        INCLUDE_VITALS.set(runtimeConfig.includeVitals());
        INCLUDE_EQUIPMENT.set(runtimeConfig.includeEquipment());
        INCLUDE_TARGET.set(runtimeConfig.includeTarget());
        CONTEXT_MAX_CHARS.set(runtimeConfig.contextMaxChars());
        DEBUG.set(runtimeConfig.debug());
        ALLOW_CONCURRENT_REQUEST.set(runtimeConfig.allowConcurrentRequest());
        SPEC.save();
        return runtimeConfig;
    }

    public static RuntimeConfig toRuntimeConfig(ConfigFormData formData) {
        String normalizedBaseUrl = normalizeBaseUrl(formData.baseUrl);
        validateBaseUrl(normalizedBaseUrl);

        ProviderPreset providerPreset = formData.providerPreset == null ? ProviderPreset.ALIYUN_CODING : formData.providerPreset;
        String model = sanitizeText(formData.model, DEFAULT_MODEL);
        int connectTimeoutMs = parseInt("连接超时", formData.connectTimeoutMs, 500, 60_000);
        int requestTimeoutMs = parseInt("请求超时", formData.requestTimeoutMs, 1_000, 120_000);
        double temperature = parseDouble("temperature", formData.temperature, 0.0D, 2.0D);
        int maxTokens = parseInt("maxTokens", formData.maxTokens, 32, 4_096);
        double topP = parseDouble("topP", formData.topP, 0.0D, 1.0D);
        double presencePenalty = parseDouble("presencePenalty", formData.presencePenalty, -2.0D, 2.0D);
        double frequencyPenalty = parseDouble("frequencyPenalty", formData.frequencyPenalty, -2.0D, 2.0D);
        Integer seed = parseOptionalSeed(formData.seed);
        int contextMaxChars = parseInt("contextMaxChars", formData.contextMaxChars, 128, 8_192);
        String systemPrompt = sanitizeText(formData.systemPrompt, DEFAULT_SYSTEM_PROMPT);
        String effectiveApiKey = trimToEmpty(formData.effectiveApiKey());
        String apiKeySource = formData.apiKeySourceLabel();

        if (providerPreset.apiKeyRecommended() && effectiveApiKey.isBlank()) {
            throw new IllegalArgumentException(providerPreset.displayName() + " 预设通常需要 API Key。");
        }

        return new RuntimeConfig(
                formData.enabled,
                providerPreset,
                normalizedBaseUrl,
                model,
                connectTimeoutMs,
                requestTimeoutMs,
                temperature,
                maxTokens,
                topP,
                presencePenalty,
                frequencyPenalty,
                seed,
                formData.debug,
                formData.allowConcurrentRequest,
                effectiveApiKey,
                apiKeySource,
                systemPrompt,
                formData.toolsEnabled,
                formData.toolChoiceMode == null ? ToolChoiceMode.OFF : formData.toolChoiceMode,
                formData.includePlayerIdentity,
                formData.includeDimension,
                formData.includePosition,
                formData.includeVitals,
                formData.includeEquipment,
                formData.includeTarget,
                contextMaxChars
        );
    }

    public static String normalizeBaseUrl(String baseUrl) {
        String sanitized = trimToEmpty(baseUrl);
        if (sanitized.isEmpty()) {
            return ProviderPreset.ALIYUN_CODING.defaultBaseUrl();
        }

        sanitized = sanitized.replaceAll("/+$", "");
        String lower = sanitized.toLowerCase();
        if (lower.endsWith("/chat/completions")) {
            return sanitized.substring(0, sanitized.length() - "/chat/completions".length());
        }
        if (lower.endsWith("/models")) {
            return sanitized.substring(0, sanitized.length() - "/models".length());
        }
        return sanitized;
    }

    public static String sanitizeText(String value, String fallback) {
        String sanitized = trimToEmpty(value);
        return sanitized.isEmpty() ? fallback : sanitized;
    }

    public static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private static int parseInt(String fieldName, String rawValue, int min, int max) {
        try {
            int parsed = Integer.parseInt(trimToEmpty(rawValue));
            if (parsed < min || parsed > max) {
                throw new IllegalArgumentException(fieldName + " 必须在 " + min + " 到 " + max + " 之间。");
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " 必须是整数。", exception);
        }
    }

    private static double parseDouble(String fieldName, String rawValue, double min, double max) {
        try {
            double parsed = Double.parseDouble(trimToEmpty(rawValue));
            if (parsed < min || parsed > max) {
                throw new IllegalArgumentException(fieldName + " 必须在 " + min + " 到 " + max + " 之间。");
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " 必须是数字。", exception);
        }
    }

    private static Integer parseOptionalSeed(String rawValue) {
        String sanitized = trimToEmpty(rawValue);
        if (sanitized.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(sanitized);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("seed 必须是整数。", exception);
        }
    }

    private static void validateBaseUrl(String baseUrl) {
        try {
            URI uri = new URI(baseUrl);
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new IllegalArgumentException("baseUrl 必须以 http:// 或 https:// 开头。");
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException("baseUrl 必须包含可解析的主机名。");
            }
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException("baseUrl 不是有效 URL。", exception);
        }
    }
}
