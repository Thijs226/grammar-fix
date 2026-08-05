package com.thijs226.grammarfix.config;

import com.thijs226.grammarfix.compat.ScreenController;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ConfigScreen extends Screen {
    private final Screen parent;
    private EditBox apiKeyField;
    private EditBox modelField;

    public ConfigScreen(Screen parent) {
        super(Component.literal("GrammarFix Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 3;
        Config config = Config.getInstance();

        this.apiKeyField = new EditBox(
                this.font,
                centerX - 100,
                startY,
                200,
                20,
                Component.literal("1min.AI API key"));
        this.apiKeyField.setHint(Component.literal("Enter your 1min.AI API key"));
        this.apiKeyField.setMaxLength(256);
        this.apiKeyField.setValue(config.apiKey);
        this.addRenderableWidget(this.apiKeyField);

        this.modelField = new EditBox(
                this.font,
                centerX - 100,
                startY + 50,
                200,
                20,
                Component.literal("Model"));
        this.modelField.setHint(Component.literal(Config.DEFAULT_MODEL));
        this.modelField.setMaxLength(64);
        this.modelField.setValue(config.getResolvedModel());
        this.addRenderableWidget(this.modelField);

        this.addRenderableWidget(Button.builder(Component.literal("Save"), button -> {
            config.apiKey = this.apiKeyField.getValue().trim();
            config.model = sanitizeModel(this.modelField.getValue());
            Config.save();
            this.onClose();
        }).pos(centerX - 100, startY + 85).size(98, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> this.onClose())
                .pos(centerX + 2, startY + 85)
                .size(98, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int startY = this.height / 3;
        graphics.centeredText(this.font, this.title, centerX, this.height / 4, 0xFFFFFFFF);
        graphics.text(this.font, "API Key", centerX - 100, startY - 12, 0xFFA0A0A0);
        graphics.text(this.font, "Model", centerX - 100, startY + 38, 0xFFA0A0A0);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        // The menu is opened from the chat command during the same render frame.
        // A blurred chat background may already exist, so requesting another blur crashes.
        graphics.fill(0, 0, this.width, this.height, 0xB0000000);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            ScreenController.setScreen(this.minecraft, this.parent);
        }
    }

    private static String sanitizeModel(String value) {
        if (value == null || value.isBlank()) {
            return Config.DEFAULT_MODEL;
        }

        return value.trim();
    }
}
