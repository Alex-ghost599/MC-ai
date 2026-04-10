package com.alex.mcaia.ui;

import com.alex.mcaia.McAiAssistantMod;
import com.alex.mcaia.util.TextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ChatRenderer {
    private static final int MAX_LINE_LENGTH = 90;

    private ChatRenderer() {
    }

    public static void renderReply(String reply) {
        renderLines(TextUtils.wrapLines(reply, MAX_LINE_LENGTH), ChatFormatting.AQUA);
    }

    public static void renderInfo(String message) {
        renderLines(List.of(message), ChatFormatting.GRAY);
    }

    public static void renderError(String message) {
        renderLines(List.of(message), ChatFormatting.RED);
    }

    public static void renderDebug(List<String> lines) {
        renderLines(lines, ChatFormatting.YELLOW);
    }

    private static void renderLines(List<String> lines, ChatFormatting color) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            if (minecraft.player == null) {
                McAiAssistantMod.LOGGER.warn("Unable to render chat output because the player is null.");
                return;
            }

            for (String line : lines) {
                Component message = Component.literal("[AI] ").withStyle(color)
                        .append(Component.literal(line).withStyle(ChatFormatting.WHITE));
                minecraft.player.sendSystemMessage(message);
            }
        });
    }
}
