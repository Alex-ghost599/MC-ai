package com.alex.mcaia.prompt;

import com.alex.mcaia.config.ProviderPreset;
import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.config.ToolChoiceMode;
import com.alex.mcaia.context.GameContext;
import com.alex.mcaia.model.ChatRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptBuilderTest {
    private final PromptBuilder promptBuilder = new PromptBuilder();

    @Test
    void buildsExpectedRequestShape() {
        RuntimeConfig config = sampleConfig();
        GameContext context = new GameContext(
                "Alex",
                "minecraft:overworld",
                "10, 64, 10",
                "20.0",
                "20",
                "8",
                "minecraft:iron_sword",
                "(空)",
                "entity",
                "minecraft:zombie"
        );

        ChatRequest request = promptBuilder.buildRequest(config, "我现在该优先做什么？", context);

        assertEquals("qwen-plus", request.model());
        assertEquals(0.2D, request.temperature());
        assertEquals(240, request.maxTokens());
        assertEquals(1.0D, request.topP());
        assertEquals(0.0D, request.presencePenalty());
        assertEquals(0.0D, request.frequencyPenalty());
        assertEquals(123, request.seed());
        assertEquals(2, request.messages().size());
        assertTrue(request.messages().get(1).content().contains("【玩家问题】我现在该优先做什么？"));
    }

    @Test
    void respectsContextFlagsAndTruncation() {
        RuntimeConfig config = new RuntimeConfig(
                true,
                ProviderPreset.ALIYUN_CODING,
                "https://coding.dashscope.aliyuncs.com/v1",
                "qwen-plus",
                3_000,
                20_000,
                0.2D,
                240,
                1.0D,
                0.0D,
                0.0D,
                null,
                false,
                false,
                "",
                "未配置",
                "system prompt",
                false,
                ToolChoiceMode.OFF,
                true,
                false,
                true,
                false,
                false,
                false,
                12
        );
        GameContext context = new GameContext(
                "Alex",
                "minecraft:overworld",
                "10, 64, 10",
                "20.0",
                "20",
                "8",
                "minecraft:iron_sword",
                "(空)",
                "entity",
                "minecraft:zombie"
        );

        String content = promptBuilder.buildUserContent("test", config, context);

        assertTrue(content.contains("玩家: Alex"));
        assertFalse(content.contains("维度:"));
        assertTrue(content.contains("..."));
    }

    private static RuntimeConfig sampleConfig() {
        return new RuntimeConfig(
                true,
                ProviderPreset.ALIYUN_CODING,
                "https://coding.dashscope.aliyuncs.com/v1",
                "qwen-plus",
                3_000,
                20_000,
                0.2D,
                240,
                1.0D,
                0.0D,
                0.0D,
                123,
                false,
                false,
                "",
                "未配置",
                "system prompt",
                false,
                ToolChoiceMode.OFF,
                true,
                true,
                true,
                true,
                true,
                true,
                1_200
        );
    }
}
