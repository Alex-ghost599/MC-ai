package com.alex.mcaia.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientConfigTest {
    @Test
    void prefersEnvironmentApiKey() {
        ClientConfig.ApiKeyResolution resolution = ClientConfig.resolveApiKey("env-key", "config-key");
        assertEquals("env-key", resolution.apiKey());
        assertEquals("环境变量 MCAIA_API_KEY", resolution.source());
    }

    @Test
    void fallsBackToConfiguredApiKey() {
        ClientConfig.ApiKeyResolution resolution = ClientConfig.resolveApiKey("  ", "config-key");
        assertEquals("config-key", resolution.apiKey());
        assertEquals("本地客户端配置", resolution.source());
    }

    @Test
    void sanitizesBlankTextToFallback() {
        assertEquals("fallback", ClientConfig.sanitizeText("   ", "fallback"));
    }
}
