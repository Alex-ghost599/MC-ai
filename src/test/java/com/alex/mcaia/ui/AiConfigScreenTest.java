package com.alex.mcaia.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiConfigScreenTest {
    @Test
    void exposesLongerSingleLineLimitsForProviderAndAuthFields() {
        assertEquals(2_048, AiConfigScreen.BASE_URL_MAX_LENGTH);
        assertEquals(512, AiConfigScreen.API_KEY_MAX_LENGTH);
        assertEquals(256, AiConfigScreen.MODEL_MAX_LENGTH);
        assertEquals(32, AiConfigScreen.SEED_MAX_LENGTH);
    }

    @Test
    void usesDedicatedLimitsForNumericInputs() {
        assertEquals(16, AiConfigScreen.NUMERIC_INPUT_MAX_LENGTH);
        assertEquals(16, AiConfigScreen.CONTEXT_MAX_CHARS_INPUT_LENGTH);
        assertTrue(AiConfigScreen.API_KEY_MAX_LENGTH > 32);
        assertTrue(AiConfigScreen.BASE_URL_MAX_LENGTH > 32);
        assertTrue(AiConfigScreen.MODEL_MAX_LENGTH > 32);
    }

    @Test
    void exposesFieldLevelParameterGuidanceLabels() {
        assertTrue(AiConfigScreen.MODEL_LABEL.contains("qwen3-coder-plus"));
        assertTrue(AiConfigScreen.CONNECT_TIMEOUT_LABEL.contains("500-60000"));
        assertTrue(AiConfigScreen.REQUEST_TIMEOUT_LABEL.contains("1000-120000"));
        assertTrue(AiConfigScreen.TEMPERATURE_LABEL.contains("0-2"));
        assertTrue(AiConfigScreen.MAX_TOKENS_LABEL.contains("32-4096"));
        assertTrue(AiConfigScreen.TOP_P_LABEL.contains("0-1"));
        assertTrue(AiConfigScreen.PRESENCE_PENALTY_LABEL.contains("-2 到 2"));
        assertTrue(AiConfigScreen.FREQUENCY_PENALTY_LABEL.contains("-2 到 2"));
        assertTrue(AiConfigScreen.SEED_LABEL.contains("可选整数"));
        assertTrue(AiConfigScreen.PARAMETER_GUIDANCE.contains("temperature"));
    }
}
