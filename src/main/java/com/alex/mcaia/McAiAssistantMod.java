package com.alex.mcaia;

import com.alex.mcaia.command.AiCommandRegistrar;
import com.alex.mcaia.config.ClientConfig;
import com.alex.mcaia.context.GameContextCollector;
import com.alex.mcaia.prompt.PromptBuilder;
import com.alex.mcaia.service.AiService;
import com.alex.mcaia.service.ConfigValidationService;
import com.alex.mcaia.service.HttpAiService;
import com.alex.mcaia.service.RequestStateManager;
import com.alex.mcaia.ui.AiConfigScreen;
import com.mojang.logging.LogUtils;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(McAiAssistantMod.MODID)
public final class McAiAssistantMod {
    public static final String MODID = "mcaia";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final RequestStateManager REQUEST_STATE_MANAGER = new RequestStateManager();
    private static final GameContextCollector GAME_CONTEXT_COLLECTOR = new GameContextCollector();
    private static final PromptBuilder PROMPT_BUILDER = new PromptBuilder();
    private static final AiService AI_SERVICE = new HttpAiService(PROMPT_BUILDER, ClientConfig::snapshot);
    private static final ConfigValidationService CONFIG_VALIDATION_SERVICE = new ConfigValidationService();

    public McAiAssistantMod(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, "mcaia-client.toml");
        MinecraftForge.EVENT_BUS.addListener(AiCommandRegistrar::onRegisterClientCommands);
        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new AiConfigScreen(parent))
        );
        LOGGER.info("Initialized {} mod", MODID);
    }

    public static RequestStateManager requestStateManager() {
        return REQUEST_STATE_MANAGER;
    }

    public static GameContextCollector gameContextCollector() {
        return GAME_CONTEXT_COLLECTOR;
    }

    public static PromptBuilder promptBuilder() {
        return PROMPT_BUILDER;
    }

    public static AiService aiService() {
        return AI_SERVICE;
    }

    public static ConfigValidationService configValidationService() {
        return CONFIG_VALIDATION_SERVICE;
    }
}
