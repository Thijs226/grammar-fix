package com.thijs226.grammarfix;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.thijs226.grammarfix.command.GrammarCommand;
import com.thijs226.grammarfix.compat.ScreenController;
import com.thijs226.grammarfix.config.ConfigScreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class GrammarfixMod implements ClientModInitializer {
    public static final String MOD_ID = "grammarfix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Object CONFIG_REQUEST_LOCK = new Object();
    private static Screen pendingParent;
    private static boolean configOpenQueued;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> GrammarCommand.register(dispatcher));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Screen parent = null;
            boolean shouldOpen;

            synchronized (CONFIG_REQUEST_LOCK) {
                shouldOpen = configOpenQueued;
                if (shouldOpen) {
                    configOpenQueued = false;
                    parent = pendingParent;
                    pendingParent = null;
                }
            }

            if (shouldOpen) {
                openConfigScreen(client, parent);
            }
        });
    }

    public static void requestConfigScreen(Screen parent) {
        synchronized (CONFIG_REQUEST_LOCK) {
            pendingParent = parent;
            configOpenQueued = true;
        }
    }

    private static void openConfigScreen(Minecraft client, Screen parent) {
        if (ScreenController.getCurrentScreen(client) instanceof ConfigScreen) {
            return;
        }

        ScreenController.setScreen(client, new ConfigScreen(parent));
    }
}
