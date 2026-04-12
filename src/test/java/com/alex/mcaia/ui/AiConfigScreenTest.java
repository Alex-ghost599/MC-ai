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
}
