package com.alex.mcaia.command;

import com.alex.mcaia.McAiAssistantMod;
import com.alex.mcaia.config.ClientConfig;
import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.context.GameContext;
import com.alex.mcaia.service.RequestStateManager;
import com.alex.mcaia.ui.ChatRenderer;
import com.alex.mcaia.util.AiErrorMessages;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class AiCommand {
    private AiCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ai")
                .then(Commands.argument("question", StringArgumentType.greedyString())
                        .executes(AiCommand::execute)));
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        String question = StringArgumentType.getString(context, "question").trim();
        if (question.isEmpty()) {
            ChatRenderer.renderError("问题不能为空。");
            return 0;
        }

        RuntimeConfig config = ClientConfig.snapshot();
        if (!config.enabled()) {
            ChatRenderer.renderError("AI 助手已禁用，请检查客户端配置。");
            return 0;
        }

        GameContext gameContext;
        try {
            gameContext = McAiAssistantMod.gameContextCollector().collect(Minecraft.getInstance());
        } catch (IllegalStateException exception) {
            ChatRenderer.renderError("当前无法读取游戏状态，请进入世界后再试。");
            return 0;
        }

        RequestStateManager requestStateManager = McAiAssistantMod.requestStateManager();
        boolean acquired = false;
        if (!config.allowConcurrentRequest()) {
            acquired = requestStateManager.tryAcquire();
            if (!acquired) {
                ChatRenderer.renderError("当前已有请求在处理中，请等待上一条完成。");
                return 0;
            }
        }

        ChatRenderer.renderInfo("正在请求 AI...");
        boolean shouldRelease = acquired;
        McAiAssistantMod.aiService().ask(question, gameContext).whenComplete((reply, throwable) -> {
            if (shouldRelease) {
                requestStateManager.release();
            }

            if (throwable != null) {
                McAiAssistantMod.LOGGER.error("AI request failed", throwable);
                ChatRenderer.renderError(AiErrorMessages.toUserMessage(throwable));
                return;
            }

            ChatRenderer.renderReply(reply);
        });
        return Command.SINGLE_SUCCESS;
    }
}
