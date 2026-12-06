package dev.nebula.ui;

import dev.nebula.core.NebulaCore;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Entry points shared by menus, key binding and commands. */
public final class NebulaUi {
    private static KeyBinding openKey;
    private static KeyBinding alternateKey;
    private static boolean shortcutDown;

    private NebulaUi() { }

    public static void register() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nebula.open",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        alternateKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nebula.open_alternate",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean queued = false;
            while (openKey.wasPressed()) queued = true;
            while (alternateKey.wasPressed()) queued = true;
            // Read the actual edge as well: GUI access must not depend on a queued
            // keybind surviving vanilla input handling. Same path in single-/multiplayer.
            boolean down = held(client, openKey) || held(client, alternateKey);
            boolean pressed = !shortcutDown && (down || queued);
            shortcutDown = down;
            if (pressed && client.isWindowFocused() && client.player != null && client.currentScreen == null) {
                open(client, null);
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen || screen instanceof GameMenuScreen) {
                Screens.getButtons(screen).add(new NebulaButton(width - 94, 8, 86, 20,
                        () -> Text.literal("Nebula"), () -> true, false, () -> open(client, screen)));
                ScreenKeyboardEvents.allowKeyPress(screen).register((current, input) -> {
                    if (matchesOpenKey(input)) {
                        open(client, current);
                        return false;
                    }
                    return true;
                });
            }
        });
    }

    public static void open(MinecraftClient client, Screen parent) {
        consumeShortcut();
        client.setScreen(new NebulaClickScreen(parent, NebulaCore.get()));
    }

    private static boolean held(MinecraftClient client, KeyBinding binding) {
        InputUtil.Key key = InputUtil.fromTranslationKey(binding.getBoundKeyTranslationKey());
        if (key.getCode() < 0) return false;
        if (key.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(client.getWindow().getHandle(), key.getCode()) == GLFW.GLFW_PRESS;
        }
        return key.getCategory() == InputUtil.Type.KEYSYM && InputUtil.isKeyPressed(client.getWindow(), key.getCode());
    }

    public static boolean matchesOpenKey(KeyInput input) {
        return openKey.matchesKey(input) || alternateKey.matchesKey(input);
    }

    public static boolean isOpenKey(InputUtil.Key key) {
        return openKey.getBoundKeyTranslationKey().equals(key.getTranslationKey())
                || alternateKey.getBoundKeyTranslationKey().equals(key.getTranslationKey());
    }

    public static void consumeShortcut() { shortcutDown = true; }

    public static KeyBinding openKey() {
        return openKey;
    }
}
