package com.alex.mcaia.prompt;

import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.context.GameContext;
import com.alex.mcaia.model.ChatMessage;
import com.alex.mcaia.model.ChatRequest;

import java.util.List;

public final class PromptBuilder {
    public ChatRequest buildRequest(RuntimeConfig config, String question, GameContext gameContext) {
        return new ChatRequest(
                config.model(),
                config.temperature(),
                config.maxTokens(),
                List.of(
                        new ChatMessage("system", config.systemPrompt()),
                        buildUserMessage(question, gameContext)
                )
        );
    }

    public ChatMessage buildUserMessage(String question, GameContext gameContext) {
        return new ChatMessage("user", buildUserContent(question, gameContext));
    }

    public String buildUserContent(String question, GameContext gameContext) {
        return """
                【玩家问题】%s
                【游戏上下文】
                %s
                """.formatted(question.trim(), String.join("\n", gameContext.toPromptLines()));
    }

    public String buildDebugPreview(RuntimeConfig config, GameContext gameContext) {
        return """
                【System Prompt】
                %s

                【User Prompt】
                %s
                """.formatted(config.systemPrompt(), buildUserContent("<你的问题>", gameContext));
    }
}
