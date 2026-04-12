package com.alex.mcaia.ui;

import com.alex.mcaia.McAiAssistantMod;
import com.alex.mcaia.config.ClientConfig;
import com.alex.mcaia.config.ConfigFormData;
import com.alex.mcaia.config.ProviderPreset;
import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.config.ToolChoiceMode;
import com.alex.mcaia.service.ConfigValidationResult;
import com.alex.mcaia.service.ValidationStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Arrays;

public final class AiConfigScreen extends Screen {
    private static final int LABEL_COLOR = 0xE0E0E0;
    private static final int WARNING_COLOR = 0xE5C07B;
    private static final int ERROR_COLOR = 0xE06C75;
    private static final int SUCCESS_COLOR = 0x98C379;
    static final int BASE_URL_MAX_LENGTH = 2_048;
    static final int API_KEY_MAX_LENGTH = 512;
    static final int MODEL_MAX_LENGTH = 256;
    static final int SEED_MAX_LENGTH = 32;
    static final int NUMERIC_INPUT_MAX_LENGTH = 16;
    static final int CONTEXT_MAX_CHARS_INPUT_LENGTH = 16;
    static final String MODEL_LABEL = "模型名（例如 qwen3-coder-plus）";
    static final String CONNECT_TIMEOUT_LABEL = "连接超时（毫秒，500-60000）";
    static final String REQUEST_TIMEOUT_LABEL = "请求超时（毫秒，1000-120000）";
    static final String TEMPERATURE_LABEL = "temperature（0-2，越高越随机）";
    static final String MAX_TOKENS_LABEL = "maxTokens（32-4096，回答长度上限）";
    static final String TOP_P_LABEL = "topP（0-1，核采样）";
    static final String PRESENCE_PENALTY_LABEL = "presencePenalty（-2 到 2，鼓励新内容）";
    static final String FREQUENCY_PENALTY_LABEL = "frequencyPenalty（-2 到 2，减少重复）";
    static final String SEED_LABEL = "seed（可选整数，固定随机性）";
    static final String SYSTEM_PROMPT_LABEL = "System Prompt（给模型的全局规则）";
    static final String PARAMETER_GUIDANCE = "通常优先调 temperature；topP 保持默认即可，除非你明确知道要做核采样微调。";

    private final Screen parent;
    private ConfigFormData formData = ClientConfig.currentFormData();
    private ConfigValidationResult validationResult = ConfigValidationResult.notValidated();
    private ConfigTab currentTab = ConfigTab.PROVIDER_AUTH;

    private EditBox baseUrlBox;
    private MaskedEditBox apiKeyBox;
    private EditBox modelBox;
    private EditBox connectTimeoutBox;
    private EditBox requestTimeoutBox;
    private EditBox temperatureBox;
    private EditBox maxTokensBox;
    private EditBox topPBox;
    private EditBox presencePenaltyBox;
    private EditBox frequencyPenaltyBox;
    private EditBox seedBox;
    private EditBox contextMaxCharsBox;
    private MultiLineEditBox systemPromptBox;
    private boolean showApiKey;
    private int validationEpoch;

    public AiConfigScreen(Screen parent) {
        super(Component.literal("MC AI Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        resetWidgetReferences();
        addTabButtons();
        addPageWidgets();
        addFooterButtons();
    }

    @Override
    public void tick() {
        if (baseUrlBox != null) {
            baseUrlBox.tick();
        }
        if (apiKeyBox != null) {
            apiKeyBox.tick();
        }
        if (modelBox != null) {
            modelBox.tick();
        }
        if (connectTimeoutBox != null) {
            connectTimeoutBox.tick();
        }
        if (requestTimeoutBox != null) {
            requestTimeoutBox.tick();
        }
        if (temperatureBox != null) {
            temperatureBox.tick();
        }
        if (maxTokensBox != null) {
            maxTokensBox.tick();
        }
        if (topPBox != null) {
            topPBox.tick();
        }
        if (presencePenaltyBox != null) {
            presencePenaltyBox.tick();
        }
        if (frequencyPenaltyBox != null) {
            frequencyPenaltyBox.tick();
        }
        if (seedBox != null) {
            seedBox.tick();
        }
        if (contextMaxCharsBox != null) {
            contextMaxCharsBox.tick();
        }
        if (systemPromptBox != null) {
            systemPromptBox.tick();
        }
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        guiGraphics.drawString(font, "当前分组: " + currentTab.displayName, 20, 34, LABEL_COLOR);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderPageLabels(guiGraphics);
    }

    private void addTabButtons() {
        int startX = 20;
        int y = 52;
        int tabWidth = 110;
        for (ConfigTab tab : ConfigTab.values()) {
            Button button = Button.builder(Component.literal(tab.displayName), pressed -> {
                currentTab = tab;
                init();
            }).bounds(startX + tab.ordinal() * (tabWidth + 6), y, tabWidth, 20).build();
            button.active = tab != currentTab;
            addRenderableWidget(button);
        }
    }

    private void addPageWidgets() {
        switch (currentTab) {
            case PROVIDER_AUTH -> addProviderWidgets();
            case MODEL_REQUEST -> addModelWidgets();
            case CONTEXT_TOOLS -> addContextWidgets();
            case VALIDATION -> addValidationWidgets();
        }
    }

    private void addFooterButtons() {
        addRenderableWidget(Button.builder(Component.literal("恢复默认"), button -> {
            formData = ClientConfig.defaultFormData();
            validationResult = ConfigValidationResult.notValidated();
            init();
        }).bounds(20, height - 30, 100, 20).build());

        addRenderableWidget(Button.builder(Component.literal("取消"), button -> onClose())
                .bounds(width - 220, height - 30, 80, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("保存"), button -> saveForm())
                .bounds(width - 130, height - 30, 100, 20)
                .build());
    }

    private void addProviderWidgets() {
        int left = 20;
        int right = width / 2 + 10;
        int rowY = 86;

        addRenderableWidget(CycleButton.onOffBuilder(formData.enabled)
                .create(left, rowY, 180, 20, Component.literal("启用"), (button, value) -> {
                    formData.enabled = value;
                    markDirty();
                }));
        addRenderableWidget(CycleButton.<ProviderPreset>builder(preset -> Component.literal(preset.displayName()))
                .withValues(Arrays.asList(ProviderPreset.values()))
                .withInitialValue(formData.providerPreset)
                .create(right, rowY, 220, 20, Component.literal("提供商"), (button, value) -> {
                    formData.applyPreset(value);
                    if (baseUrlBox != null) {
                        baseUrlBox.setValue(formData.baseUrl);
                    }
                    markDirty();
                }));

        baseUrlBox = textBox(left, rowY + 36, width - 40, formData.baseUrl, BASE_URL_MAX_LENGTH, value -> formData.baseUrl = value);
        apiKeyBox = maskedBox(left, rowY + 78, width - 150, formData.localApiKey, API_KEY_MAX_LENGTH, value -> formData.localApiKey = value);
        apiKeyBox.setRevealed(showApiKey);
        addRenderableWidget(Button.builder(Component.literal(showApiKey ? "隐藏 Key" : "显示 Key"), button -> {
            showApiKey = !showApiKey;
            if (apiKeyBox != null) {
                apiKeyBox.setRevealed(showApiKey);
            }
        }).bounds(width - 120, rowY + 78, 100, 20).build());
    }

    private void addModelWidgets() {
        int left = 20;
        int right = width / 2 + 10;
        int rowY = 86;

        modelBox = textBox(left, rowY, width - 40, formData.model, MODEL_MAX_LENGTH, value -> formData.model = value);
        connectTimeoutBox = textBox(left, rowY + 36, 160, formData.connectTimeoutMs, NUMERIC_INPUT_MAX_LENGTH, value -> formData.connectTimeoutMs = value);
        requestTimeoutBox = textBox(left + 180, rowY + 36, 160, formData.requestTimeoutMs, NUMERIC_INPUT_MAX_LENGTH, value -> formData.requestTimeoutMs = value);
        temperatureBox = textBox(left, rowY + 72, 120, formData.temperature, NUMERIC_INPUT_MAX_LENGTH, value -> formData.temperature = value);
        maxTokensBox = textBox(left + 140, rowY + 72, 120, formData.maxTokens, NUMERIC_INPUT_MAX_LENGTH, value -> formData.maxTokens = value);
        topPBox = textBox(left + 280, rowY + 72, 120, formData.topP, NUMERIC_INPUT_MAX_LENGTH, value -> formData.topP = value);
        presencePenaltyBox = textBox(right, rowY + 36, 140, formData.presencePenalty, NUMERIC_INPUT_MAX_LENGTH, value -> formData.presencePenalty = value);
        frequencyPenaltyBox = textBox(right + 160, rowY + 36, 140, formData.frequencyPenalty, NUMERIC_INPUT_MAX_LENGTH, value -> formData.frequencyPenalty = value);
        seedBox = textBox(right, rowY + 72, 140, formData.seed, SEED_MAX_LENGTH, value -> formData.seed = value);

        systemPromptBox = new MultiLineEditBox(font, left, rowY + 120, width - 40, height - 270, Component.literal("systemPrompt"), Component.empty());
        systemPromptBox.setValue(formData.systemPrompt);
        systemPromptBox.setCharacterLimit(10_000);
        systemPromptBox.setValueListener(value -> {
            formData.systemPrompt = value;
            markDirty();
        });
        addRenderableWidget(systemPromptBox);
    }

    private void addContextWidgets() {
        int left = 20;
        int right = width / 2 + 10;
        int rowY = 86;

        addRenderableWidget(CycleButton.onOffBuilder(formData.toolsEnabled)
                .create(left, rowY, 180, 20, Component.literal("Tools"), (button, value) -> {
                    formData.toolsEnabled = value;
                    markDirty();
                }));
        addRenderableWidget(CycleButton.<ToolChoiceMode>builder(mode -> Component.literal(mode.displayName()))
                .withValues(Arrays.asList(ToolChoiceMode.values()))
                .withInitialValue(formData.toolChoiceMode)
                .create(right, rowY, 220, 20, Component.literal("Tool Choice"), (button, value) -> {
                    formData.toolChoiceMode = value;
                    markDirty();
                }));

        addRenderableWidget(toggle(left, rowY + 36, "玩家身份", formData.includePlayerIdentity, value -> formData.includePlayerIdentity = value));
        addRenderableWidget(toggle(left + 190, rowY + 36, "维度", formData.includeDimension, value -> formData.includeDimension = value));
        addRenderableWidget(toggle(left + 380, rowY + 36, "坐标", formData.includePosition, value -> formData.includePosition = value));
        addRenderableWidget(toggle(left, rowY + 72, "生命/饥饿/护甲", formData.includeVitals, value -> formData.includeVitals = value));
        addRenderableWidget(toggle(left + 190, rowY + 72, "装备", formData.includeEquipment, value -> formData.includeEquipment = value));
        addRenderableWidget(toggle(left + 380, rowY + 72, "目标", formData.includeTarget, value -> formData.includeTarget = value));
        addRenderableWidget(toggle(left, rowY + 108, "调试日志", formData.debug, value -> formData.debug = value));
        addRenderableWidget(toggle(left + 190, rowY + 108, "允许并发请求", formData.allowConcurrentRequest, value -> formData.allowConcurrentRequest = value));

        contextMaxCharsBox = textBox(left, rowY + 148, 180, formData.contextMaxChars, CONTEXT_MAX_CHARS_INPUT_LENGTH, value -> formData.contextMaxChars = value);
    }

    private void addValidationWidgets() {
        addRenderableWidget(Button.builder(Component.literal("验证连接"), button -> validateCurrentForm())
                .bounds(20, 86, 120, 20)
                .build());
    }

    private CycleButton<Boolean> toggle(int x, int y, String label, boolean value, java.util.function.Consumer<Boolean> consumer) {
        return CycleButton.onOffBuilder(value)
                .create(x, y, 180, 20, Component.literal(label), (button, newValue) -> {
                    consumer.accept(newValue);
                    markDirty();
                });
    }

    private EditBox textBox(int x, int y, int width, String initialValue, int maxLength, java.util.function.Consumer<String> consumer) {
        EditBox box = new EditBox(font, x, y, width, 20, Component.empty());
        box.setMaxLength(maxLength);
        box.setValue(initialValue == null ? "" : initialValue);
        box.setResponder(value -> {
            consumer.accept(value);
            markDirty();
        });
        addRenderableWidget(box);
        return box;
    }

    private MaskedEditBox maskedBox(int x, int y, int width, String initialValue, int maxLength, java.util.function.Consumer<String> consumer) {
        MaskedEditBox box = new MaskedEditBox(font, x, y, width, 20, Component.empty());
        box.setMaxLength(maxLength);
        box.setValue(initialValue == null ? "" : initialValue);
        box.setResponder(value -> {
            consumer.accept(value);
            markDirty();
        });
        addRenderableWidget(box);
        return box;
    }

    private void saveForm() {
        try {
            ClientConfig.saveFormData(formData);
            validationResult = validationResult.status() == ValidationStatus.FAILED
                    ? validationResult
                    : new ConfigValidationResult(
                    validationResult.status(),
                    "配置已保存到本地客户端配置文件。",
                    validationResult.connectivityMessage(),
                    validationResult.modelMessage(),
                    validationResult.toolMessage(),
                    validationResult.toolCapability()
            );
        } catch (IllegalArgumentException exception) {
            validationResult = ConfigValidationResult.failed("保存失败：" + exception.getMessage());
            currentTab = ConfigTab.VALIDATION;
            init();
        }
    }

    private void validateCurrentForm() {
        final RuntimeConfig runtimeConfig;
        try {
            runtimeConfig = ClientConfig.toRuntimeConfig(formData.copy());
        } catch (IllegalArgumentException exception) {
            validationResult = ConfigValidationResult.failed("本地校验失败：" + exception.getMessage());
            init();
            return;
        }

        final int epoch = ++validationEpoch;
        validationResult = ConfigValidationResult.validating();
        init();
        McAiAssistantMod.configValidationService().validate(runtimeConfig).whenComplete((result, throwable) -> {
            if (minecraft == null) {
                return;
            }
            minecraft.execute(() -> {
                if (epoch != validationEpoch) {
                    return;
                }
                if (throwable != null) {
                    Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                    validationResult = ConfigValidationResult.failed("验证失败：" + cause.getMessage());
                } else {
                    validationResult = result;
                }
                init();
            });
        });
    }

    private void markDirty() {
        if (validationResult.status() != ValidationStatus.NOT_VALIDATED) {
            validationEpoch++;
            validationResult = ConfigValidationResult.notValidated();
        }
    }

    private void renderPageLabels(GuiGraphics guiGraphics) {
        int left = 20;
        int baseY = 72;
        switch (currentTab) {
            case PROVIDER_AUTH -> {
                guiGraphics.drawString(font, "启用 / 提供商预设", left, baseY, LABEL_COLOR);
                guiGraphics.drawString(font, "Base URL（根地址，不含 /chat/completions）", left, baseY + 50, LABEL_COLOR);
                guiGraphics.drawString(font, "API Key（默认掩码显示）", left, baseY + 92, LABEL_COLOR);
                guiGraphics.drawString(font, "当前 Key 来源: " + formData.apiKeySourceLabel(), left, baseY + 118, formData.hasEnvironmentApiKey() ? WARNING_COLOR : LABEL_COLOR);
                if (formData.hasEnvironmentApiKey()) {
                    guiGraphics.drawString(font, "当前验证和运行时都会优先使用环境变量中的 Key。", left, baseY + 134, WARNING_COLOR);
                }
            }
            case MODEL_REQUEST -> {
                int right = width / 2 + 10;
                guiGraphics.drawString(font, MODEL_LABEL, left, baseY, LABEL_COLOR);
                guiGraphics.drawString(font, CONNECT_TIMEOUT_LABEL, left, baseY + 36, LABEL_COLOR);
                guiGraphics.drawString(font, REQUEST_TIMEOUT_LABEL, left + 180, baseY + 36, LABEL_COLOR);
                guiGraphics.drawString(font, TEMPERATURE_LABEL, left, baseY + 72, LABEL_COLOR);
                guiGraphics.drawString(font, MAX_TOKENS_LABEL, left + 140, baseY + 72, LABEL_COLOR);
                guiGraphics.drawString(font, TOP_P_LABEL, left + 280, baseY + 72, LABEL_COLOR);
                guiGraphics.drawWordWrap(font, Component.literal(PRESENCE_PENALTY_LABEL), right, baseY + 36, 150, LABEL_COLOR);
                guiGraphics.drawWordWrap(font, Component.literal(FREQUENCY_PENALTY_LABEL), right + 160, baseY + 36, 150, LABEL_COLOR);
                guiGraphics.drawString(font, SEED_LABEL, right, baseY + 72, LABEL_COLOR);
                guiGraphics.drawWordWrap(font, Component.literal(PARAMETER_GUIDANCE), left, baseY + 112, width - 40, WARNING_COLOR);
                guiGraphics.drawString(font, SYSTEM_PROMPT_LABEL, left, baseY + 142, LABEL_COLOR);
            }
            case CONTEXT_TOOLS -> {
                guiGraphics.drawString(font, "Tools 配置", left, baseY, LABEL_COLOR);
                guiGraphics.drawString(font, "游戏上下文采集开关", left, baseY + 36, LABEL_COLOR);
                guiGraphics.drawString(font, "上下文最大字符数", left, baseY + 148, LABEL_COLOR);
            }
            case VALIDATION -> {
                int color = switch (validationResult.status()) {
                    case PASSED -> SUCCESS_COLOR;
                    case WARNING -> WARNING_COLOR;
                    case FAILED -> ERROR_COLOR;
                    default -> LABEL_COLOR;
                };
                guiGraphics.drawString(font, "状态: " + validationResult.status().displayName(), left, baseY, color);
                guiGraphics.drawWordWrap(font, Component.literal(validationResult.summary()), left, baseY + 28, width - 40, color);
                guiGraphics.drawString(font, "连接 / 鉴权: " + validationResult.connectivityMessage(), left, baseY + 76, LABEL_COLOR);
                guiGraphics.drawWordWrap(font, Component.literal("模型检查: " + validationResult.modelMessage()), left, baseY + 100, width - 40, LABEL_COLOR);
                guiGraphics.drawWordWrap(font, Component.literal("Tool 能力: " + validationResult.toolMessage() + "（" + validationResult.toolCapability().displayName() + "）"), left, baseY + 140, width - 40, LABEL_COLOR);
            }
        }
    }

    private void resetWidgetReferences() {
        baseUrlBox = null;
        apiKeyBox = null;
        modelBox = null;
        connectTimeoutBox = null;
        requestTimeoutBox = null;
        temperatureBox = null;
        maxTokensBox = null;
        topPBox = null;
        presencePenaltyBox = null;
        frequencyPenaltyBox = null;
        seedBox = null;
        contextMaxCharsBox = null;
        systemPromptBox = null;
    }

    private enum ConfigTab {
        PROVIDER_AUTH("Provider & Auth"),
        MODEL_REQUEST("Model & Request"),
        CONTEXT_TOOLS("Context & Tools"),
        VALIDATION("Validation");

        private final String displayName;

        ConfigTab(String displayName) {
            this.displayName = displayName;
        }
    }
}
