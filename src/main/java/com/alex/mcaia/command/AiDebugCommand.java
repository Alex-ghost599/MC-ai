package com.alex.mcaia.command;

import com.alex.mcaia.McAiAssistantMod;
import com.alex.mcaia.config.ClientConfig;
import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.context.GameContext;
import com.alex.mcaia.ui.ChatRenderer;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.ArrayList;
import java.util.List;

public final class AiDebugCommand {
    private AiDebugCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ai_debug")
                .executes(context -> execute()));
    }

    private static int execute() {
        RuntimeConfig config = ClientConfig.snapshot();
        GameContext gameContext;
        try {
            gameContext = McAiAssistantMod.gameContextCollector().collect(Minecraft.getInstance());
        } catch (IllegalStateException exception) {
            ChatRenderer.renderError("当前无法读取游戏状态，请进入世界后再试。");
            return 0;
        }

        List<String> lines = new ArrayList<>();
        lines.add("Context:");
        lines.addAll(gameContext.toPromptLines());
        lines.add("");
        lines.addAll(List.of(McAiAssistantMod.promptBuilder().buildDebugPreview(config, gameContext).split("\n")));
        ChatRenderer.renderDebug(lines);
        return Command.SINGLE_SUCCESS;
    }
}
