package dev.nebula.ui;

import dev.nebula.core.NebulaCore;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Entry points shared by menus, key binding and commands. */
public final class NebulaUi {
    private static KeyBinding openKey;

    private NebulaUi() { }

    public static void register() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nebula.open",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) open(client, null);
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen || screen instanceof GameMenuScreen) {
                Screens.getButtons(screen).add(new NebulaButton(width - 94, 8, 86, 20,
                        () -> Text.literal("Nebula"), () -> true, false, () -> open(client, screen)));
                ScreenKeyboardEvents.allowKeyPress(screen).register((current, input) -> {
                    if (openKey.matchesKey(input)) {
                        open(client, current);
                        return false;
                    }
                    return true;
                });
            }
        });
    }

    public static void open(MinecraftClient client, Screen parent) {
        client.setScreen(new NebulaScreen(parent, NebulaCore.get()));
    }

    public static KeyBinding openKey() {
        return openKey;
    }
}
