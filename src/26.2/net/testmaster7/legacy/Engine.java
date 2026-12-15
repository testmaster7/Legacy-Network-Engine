package net.testmaster7.legacy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class Engine implements ClientModInitializer {
    static Settings prefs;
    static KeyMapping key;

    @Override public void onInitializeClient() {
        prefs = new Settings(FabricLoader.getInstance().getConfigDir().resolve("legacy-network.properties"));
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.legacy_network.toggle",
            InputConstants.KEY_I, KeyMapping.Category.register(Identifier.fromNamespaceAndPath("legacy_network","controls"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (client.gui.screen() != null || client.player == null) continue;
                if (client.hasShiftDown()) {
                    client.gui.setScreen(new Panel(null));
                } else {
                    prefs.toggle();
                    client.player.sendOverlayMessage(Component.literal("Legacy Network • " + prefs.region +
                        (prefs.enabled ? " ON" : " OFF")));
                }
            }
        });
        ScreenEvents.AFTER_INIT.register((client,screen,w,h) -> {
            if (!(screen instanceof JoinMultiplayerScreen || screen instanceof TitleScreen)) return;
            ScreenKeyboardEvents.allowKeyPress(screen).register((parent,input) -> {
                if (!key.matches(input)) return true;
                if (input.hasShiftDown()) client.gui.setScreen(new Panel(parent));
                else {
                    prefs.toggle();
                    client.gui.setScreen(new Panel(parent));
                }
                return false;
            });
        });
    }
}
