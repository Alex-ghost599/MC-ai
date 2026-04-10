package com.alex.mcaia.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;

public final class AiCommandRegistrar {
    private AiCommandRegistrar() {
    }

    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        AiCommand.register(dispatcher);
        AiAboutCommand.register(dispatcher);
        AiDebugCommand.register(dispatcher);
    }
}
