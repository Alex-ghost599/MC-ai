package com.alex.mcaia.command;

import com.alex.mcaia.McAiAssistantMod;
import com.alex.mcaia.config.ClientConfig;
import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.ui.ChatRenderer;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.List;

public final class AiAboutCommand {
    private AiAboutCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ai_about")
                .executes(context -> execute()));
    }

    private static int execute() {
        RuntimeConfig config = ClientConfig.snapshot();
        ChatRenderer.renderDebug(List.of(
                "enabled = " + config.enabled(),
                "provider = " + config.providerPreset().name(),
                "baseUrl = " + config.baseUrl(),
                "model = " + config.model(),
                "requestTimeoutMs = " + config.requestTimeoutMs(),
                "topP = " + config.topP(),
                "presencePenalty = " + config.presencePenalty(),
                "frequencyPenalty = " + config.frequencyPenalty(),
                "debug = " + config.debug(),
                "allowConcurrentRequest = " + config.allowConcurrentRequest(),
                "apiKey = " + config.apiKeySource() + " (" + config.maskedApiKeyTail() + ")",
                "tools = " + config.toolsEnabled() + " / " + config.toolChoiceMode().name(),
                "context = " + config.contextSummary(),
                "inFlight = " + McAiAssistantMod.requestStateManager().isInFlight()
        ));
        return Command.SINGLE_SUCCESS;
    }
}
