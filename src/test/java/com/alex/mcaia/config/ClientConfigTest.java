package com.alex.mcaia.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientConfigTest {
    @Test
    void normalizesLegacyChatCompletionUrl() {
        assertEquals("https://api.openai.com/v1", ClientConfig.normalizeBaseUrl("https://api.openai.com/v1/chat/completions"));
    }

    @Test
    void trimsModelsEndpointToBaseUrl() {
        assertEquals("http://127.0.0.1:11434/v1", ClientConfig.normalizeBaseUrl("http://127.0.0.1:11434/v1/models"));
    }

    @Test
    void usesEnvironmentApiKeyOverLocalValue() {
        ConfigFormData formData = ClientConfig.defaultFormData();
        formData.localApiKey = "local-key";
        ConfigFormData envOverride = new ConfigFormData("env-key");
        envOverride.enabled = formData.enabled;
        envOverride.providerPreset = formData.providerPreset;
        envOverride.baseUrl = formData.baseUrl;
        envOverride.model = formData.model;
        envOverride.localApiKey = formData.localApiKey;
        envOverride.connectTimeoutMs = formData.connectTimeoutMs;
        envOverride.requestTimeoutMs = formData.requestTimeoutMs;
        envOverride.temperature = formData.temperature;
        envOverride.maxTokens = formData.maxTokens;
        envOverride.topP = formData.topP;
        envOverride.presencePenalty = formData.presencePenalty;
        envOverride.frequencyPenalty = formData.frequencyPenalty;
        envOverride.seed = formData.seed;
        envOverride.systemPrompt = formData.systemPrompt;
        envOverride.toolsEnabled = formData.toolsEnabled;
        envOverride.toolChoiceMode = formData.toolChoiceMode;
        envOverride.includePlayerIdentity = formData.includePlayerIdentity;
        envOverride.includeDimension = formData.includeDimension;
        envOverride.includePosition = formData.includePosition;
        envOverride.includeVitals = formData.includeVitals;
        envOverride.includeEquipment = formData.includeEquipment;
        envOverride.includeTarget = formData.includeTarget;
        envOverride.contextMaxChars = formData.contextMaxChars;
        envOverride.debug = formData.debug;
        envOverride.allowConcurrentRequest = formData.allowConcurrentRequest;

        RuntimeConfig runtimeConfig = ClientConfig.toRuntimeConfig(envOverride);

        assertEquals("env-key", runtimeConfig.effectiveApiKey());
        assertEquals("环境变量覆盖", runtimeConfig.apiKeySource());
    }

    @Test
    void keepsLongLocalApiKeyInRuntimeConfig() {
        ConfigFormData formData = ClientConfig.defaultFormData();
        formData.localApiKey = "dashscope_" + "a".repeat(64);

        RuntimeConfig runtimeConfig = ClientConfig.toRuntimeConfig(formData);

        assertEquals(formData.localApiKey, runtimeConfig.effectiveApiKey());
        assertEquals("本地配置", runtimeConfig.apiKeySource());
    }

    @Test
    void parsesOptionalSeed() {
        ConfigFormData formData = ClientConfig.defaultFormData();
        formData.providerPreset = ProviderPreset.CUSTOM;
        formData.seed = "123";

        RuntimeConfig runtimeConfig = ClientConfig.toRuntimeConfig(formData);

        assertEquals(123, runtimeConfig.seed());
    }

    @Test
    void leavesBlankSeedAsNull() {
        ConfigFormData formData = ClientConfig.defaultFormData();
        formData.providerPreset = ProviderPreset.CUSTOM;
        formData.seed = "";

        RuntimeConfig runtimeConfig = ClientConfig.toRuntimeConfig(formData);

        assertNull(runtimeConfig.seed());
    }

    @Test
    void rejectsOutOfRangeContextChars() {
        ConfigFormData formData = ClientConfig.defaultFormData();
        formData.contextMaxChars = "10";

        assertThrows(IllegalArgumentException.class, () -> ClientConfig.toRuntimeConfig(formData));
    }
}
