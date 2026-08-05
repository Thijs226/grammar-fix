package com.thijs226.grammarfix.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import com.thijs226.grammarfix.GrammarfixMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenController {
    private ScreenController() {
    }

    public static Screen getCurrentScreen(Minecraft client) {
        Object gui = getFieldValue(client, "gui");
        Object guiScreen = invokeNoArgs(gui, "screen");
        if (guiScreen instanceof Screen screen) {
            return screen;
        }

        Object legacyScreen = getFieldValue(client, "screen");
        return legacyScreen instanceof Screen screen ? screen : null;
    }

    public static void setScreen(Minecraft client, Screen screen) {
        if (invokeScreenMethod(client, "setScreen", screen)) {
            return;
        }

        Object gui = getFieldValue(client, "gui");
        if (invokeScreenMethod(gui, "setScreen", screen)) {
            return;
        }

        GrammarfixMod.LOGGER.error("Could not open screen because no compatible screen setter was found");
    }

    private static Object getFieldValue(Object target, String fieldName) {
        if (target == null) {
            return null;
        }

        try {
            Field field = target.getClass().getField(fieldName);
            return field.get(target);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Object invokeNoArgs(Object target, String methodName) {
        if (target == null) {
            return null;
        }

        try {
            Method method = target.getClass().getMethod(methodName);
            return method.invoke(target);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static boolean invokeScreenMethod(Object target, String methodName, Screen screen) {
        if (target == null) {
            return false;
        }

        try {
            Method method = target.getClass().getMethod(methodName, Screen.class);
            method.invoke(target, screen);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
