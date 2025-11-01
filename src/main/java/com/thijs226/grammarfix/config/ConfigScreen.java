
package com.thijs226.grammarfix.config;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class ConfigScreen extends Screen {

    private TextFieldWidget apiKeyField;
    private TextFieldWidget modelField;
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Text.literal("GrammarFix Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 3;
        Config cfg = Config.getInstance();

        apiKeyField = new TextFieldWidget(
                this.textRenderer,
                centerX - 100, y,
                200, 20,
                Text.empty());
        apiKeyField.setPlaceholder(Text.literal("Enter your OpenAI key…"));
        apiKeyField.setMaxLength(128);
        apiKeyField.setText(cfg.apiKey);
        this.addDrawableChild(apiKeyField);

        // Save button
        this.addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(Text.literal("Save"), btn -> {
            cfg.apiKey = apiKeyField.getText().trim();
            cfg.model = sanitizeModel(modelField.getText());
            Config.save();
            this.close();
        }).dimensions(centerX - 100, y + 30, 98, 20).build());

        // Get key button
        this.addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(Text.literal("Get your free API key"), btn -> {
            Util.getOperatingSystem().open("https://1min.ai?referrer_id=05c4ec9c-fe0c-4be9-95a4-4e6a0a6ca383");
        }).dimensions(centerX + 2, y + 30, 100, 20).build());

        modelField = new TextFieldWidget(
                this.textRenderer,
                centerX - 100, y + 60,
                200, 20,
                Text.empty());
        modelField.setPlaceholder(Text.literal(Config.DEFAULT_MODEL));
        modelField.setMaxLength(64);
        modelField.setText(cfg.getResolvedModel());
        this.addDrawableChild(modelField);

    }
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        float titleX = (this.width - this.textRenderer.getWidth(this.title)) / 2f;
        RenderCompat.drawText(context, this.textRenderer, this.title, (int) titleX, this.height / 4, 0xFFFFFF, true);

        if (this.textRenderer != null) {
            int labelX = this.width / 2 - 100;
            int apiKeyLabelY = this.height / 3 - 12;
            int modelLabelY = this.height / 3 + 48;

            RenderCompat.drawText(context, this.textRenderer, Text.literal("API Key"), labelX, apiKeyLabelY, 0xA0A0A0, true);
            RenderCompat.drawText(context, this.textRenderer, Text.literal("Model"), labelX, modelLabelY, 0xA0A0A0, true);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { // Escape
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        net.minecraft.client.MinecraftClient.getInstance().setScreen(parent);
    }


    private String sanitizeModel(String value) {
        if (value == null || value.isBlank()) {
            return Config.DEFAULT_MODEL;
        }
        return value.trim();
    }

}