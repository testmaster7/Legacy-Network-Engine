package net.testmaster7.legacy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class Engine implements ClientModInitializer {
    static Settings prefs;
    static KeyBinding key;

    @Override public void onInitializeClient() {
        prefs = new Settings(FabricLoader.getInstance().getConfigDir().resolve("legacy-network.properties"));
        key = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.legacy_network.toggle",
            GLFW.GLFW_KEY_I, KeyBinding.Category.create(Identifier.of("legacy_network","controls"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                if (client.currentScreen != null || client.player == null) continue;
                if (InputUtil.isKeyPressed(client.getWindow(),GLFW.GLFW_KEY_LEFT_SHIFT)
                    || InputUtil.isKeyPressed(client.getWindow(),GLFW.GLFW_KEY_RIGHT_SHIFT)) {
                    client.setScreen(new Panel(null));
                } else {
                    prefs.toggle();
                    client.player.sendMessage(Text.literal("Legacy Network • " + prefs.region +
                        (prefs.enabled ? net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.81ff") : net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.fbd2f"))),true);
                }
            }
        });
        ScreenEvents.AFTER_INIT.register((client,screen,w,h) -> {
            if (!(screen instanceof MultiplayerScreen || screen instanceof TitleScreen)) return;
            ScreenKeyboardEvents.allowKeyPress(screen).register((parent,input) -> {
                if (!key.matchesKey(input)) return true;
                if (input.hasShift()) client.setScreen(new Panel(parent));
                else {
                    prefs.toggle();
                    client.setScreen(new Panel(parent));
                }
                return false;
            });
        });
    }
}
