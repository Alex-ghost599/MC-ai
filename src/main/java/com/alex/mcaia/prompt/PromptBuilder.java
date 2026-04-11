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
                config.topP(),
                config.presencePenalty(),
                config.frequencyPenalty(),
                config.seed(),
                List.of(
                        new ChatMessage("system", config.systemPrompt()),
                        buildUserMessage(question, config, gameContext)
                )
        );
    }

    public ChatMessage buildUserMessage(String question, RuntimeConfig config, GameContext gameContext) {
        return new ChatMessage("user", buildUserContent(question, config, gameContext));
    }

    public String buildUserContent(String question, RuntimeConfig config, GameContext gameContext) {
        return """
                【玩家问题】%s
                【游戏上下文】
                %s
                """.formatted(question.trim(), renderContext(config, gameContext));
    }

    public String buildDebugPreview(RuntimeConfig config, GameContext gameContext) {
        return """
                【System Prompt】
                %s

                【User Prompt】
                %s
                """.formatted(config.systemPrompt(), buildUserContent("<你的问题>", config, gameContext));
    }

    private String renderContext(RuntimeConfig config, GameContext gameContext) {
        StringBuilder builder = new StringBuilder();
        appendLine(builder, config.includePlayerIdentity(), "玩家: " + gameContext.playerName());
        appendLine(builder, config.includeDimension(), "维度: " + gameContext.dimensionId());
        appendLine(builder, config.includePosition(), "坐标: " + gameContext.position());
        if (config.includeVitals()) {
            appendLine(builder, true, "生命值: " + gameContext.health());
            appendLine(builder, true, "饥饿值: " + gameContext.hunger());
            appendLine(builder, true, "护甲值: " + gameContext.armor());
        }
        if (config.includeEquipment()) {
            appendLine(builder, true, "主手物品: " + gameContext.mainHandItem());
            appendLine(builder, true, "副手物品: " + gameContext.offHandItem());
        }
        if (config.includeTarget()) {
            appendLine(builder, true, "当前目标类型: " + gameContext.targetType());
            appendLine(builder, true, "当前目标名称: " + gameContext.targetName());
        }

        String rendered = builder.isEmpty() ? "(未启用额外游戏上下文)" : builder.toString().trim();
        if (rendered.length() <= config.contextMaxChars()) {
            return rendered;
        }
        return rendered.substring(0, config.contextMaxChars()) + "...";
    }

    private void appendLine(StringBuilder builder, boolean enabled, String line) {
        if (!enabled) {
            return;
        }
        if (!builder.isEmpty()) {
            builder.append('\n');
        }
        builder.append(line);
    }
}
