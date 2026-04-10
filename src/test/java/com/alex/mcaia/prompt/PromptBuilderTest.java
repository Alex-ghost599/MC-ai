package com.alex.mcaia.prompt;

import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.context.GameContext;
import com.alex.mcaia.model.ChatRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptBuilderTest {
    private final PromptBuilder promptBuilder = new PromptBuilder();

    @Test
    void buildsExpectedRequestShape() {
        RuntimeConfig config = new RuntimeConfig(
                true,
                "http://127.0.0.1:8080/v1/chat/completions",
                "qwen-plus",
                3_000,
                20_000,
                0.2D,
                240,
                false,
                false,
                "",
                "未配置",
                "system prompt"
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

        ChatRequest request = promptBuilder.buildRequest(config, "我现在该优先做什么？", context);

        assertEquals("qwen-plus", request.model());
        assertEquals(0.2D, request.temperature());
        assertEquals(240, request.maxTokens());
        assertEquals(2, request.messages().size());
        assertEquals("system", request.messages().get(0).role());
        assertEquals("system prompt", request.messages().get(0).content());
        assertEquals("user", request.messages().get(1).role());
        assertTrue(request.messages().get(1).content().contains("【玩家问题】我现在该优先做什么？"));
        assertTrue(request.messages().get(1).content().contains("玩家: Alex"));
        assertTrue(request.messages().get(1).content().contains("当前目标名称: minecraft:zombie"));
    }
}
