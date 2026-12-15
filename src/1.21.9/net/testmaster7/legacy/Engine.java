package net.testmaster7.legacy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class Engine implements ClientModInitializer {
    static Settings prefs;
    static KeyMapping key;

    @Override public void onInitializeClient() {
        prefs = new Settings(FabricLoader.getInstance().getConfigDir().resolve("legacy-network.properties"));
        key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.legacy_network.toggle",
            InputConstants.KEY_I, KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath("legacy_network","controls"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (client.screen != null || client.player == null) continue;
                if (client.hasShiftDown()) {
                    client.setScreen(new Panel(null));
                } else {
                    prefs.toggle();
                    client.player.displayClientMessage(Component.literal("Legacy Network • " + prefs.region +
                        (prefs.enabled ? " ON" : " OFF")), true);
                }
            }
        });
        ScreenEvents.AFTER_INIT.register((client,screen,w,h) -> {
            if (!(screen instanceof JoinMultiplayerScreen || screen instanceof TitleScreen)) return;
            ScreenKeyboardEvents.allowKeyPress(screen).register((parent,input) -> {
                if (!key.matches(input)) return true;
                if (input.hasShiftDown()) client.setScreen(new Panel(parent));
                else {
                    prefs.toggle();
                    client.setScreen(new Panel(parent));
                }
                return false;
            });
        });
    }
}
