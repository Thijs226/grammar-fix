package com.thijs226.grammarfix.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.thijs226.grammarfix.GrammarfixMod;
import com.thijs226.grammarfix.compat.ScreenController;
import com.thijs226.grammarfix.network.GrammarApi;

import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

public final class GrammarCommand {
    private GrammarCommand() {
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommands.literal("gram")
                .then(ClientCommands.argument("message", StringArgumentType.greedyString())
                        .executes(ctx -> executeCorrection(
                                ctx.getSource(),
                                StringArgumentType.getString(ctx, "message")))));

        dispatcher.register(ClientCommands.literal("grammar")
                .then(ClientCommands.argument("message", StringArgumentType.greedyString())
                        .executes(ctx -> executeCorrection(
                                ctx.getSource(),
                                StringArgumentType.getString(ctx, "message")))));

        dispatcher.register(ClientCommands.literal("gramenu")
                .executes(ctx -> {
                    var client = ctx.getSource().getClient();
                    client.execute(() -> GrammarfixMod.requestConfigScreen(
                            ScreenController.getCurrentScreen(client)));
                    ctx.getSource().sendFeedback(Component.literal("Opening GrammarFix settings"));
                    return 1;
                }));
    }

    private static int executeCorrection(FabricClientCommandSource source, String original) {
        GrammarApi.correctGrammar(original).thenAccept(result -> {
            if (result == null || result.isBlank()) {
                source.sendError(Component.literal("Grammar correction failed. Check your API key and model."));
                return;
            }

            var client = source.getClient();
            client.execute(() -> {
                client.keyboardHandler.setClipboard(result);
                source.sendFeedback(Component.literal(
                        "Corrected text copied to your clipboard. Press Ctrl+V in chat."));
            });
        });

        return 1;
    }
}
