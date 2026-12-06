package dev.nebula.module;

import dev.nebula.command.ChatOutput;
import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.TickEvent;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Verwaltet alle Module: Registrierung, Suche (case-insensitive + Alias ueber
 * Praefix) und pro Modul registrierte Keybinds (Standard: ungebunden,
 * Kategorie "Misc" in vanilla-Steuereinstellungen).
 */
public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return List.copyOf(modules);
    }

    /**
     * Sucht ein Modul: exakt (case-insensitive) oder eindeutig per Praefix.
     *
     * @return das Modul oder {@code null}
     */
    public Module findModule(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        for (Module module : modules) {
            if (module.getName().toLowerCase(Locale.ROOT).equals(normalized)) {
                return module;
            }
        }
        Module found = null;
        for (Module module : modules) {
            if (module.getName().toLowerCase(Locale.ROOT).startsWith(normalized)) {
                if (found != null) {
                    return null; // mehrdeutig
                }
                found = module;
            }
        }
        return found;
    }

    /**
     * Registriert fuer jedes Modul einen Keybind (Default: ungebunden) bei
     * Fabric und verknüpft ihn mit dem Modul.
     */
    public void registerKeyBinds() {
        for (Module module : modules) {
            KeyBinding keyBinding = new KeyBinding(
                    "key.nebula.module." + module.getName().toLowerCase(Locale.ROOT),
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_UNKNOWN,
                    KeyBinding.Category.MISC);
            KeyBindingHelper.registerKeyBinding(keyBinding);
            module.attachKeyBinding(keyBinding);
        }
    }

    /**
     * Prueft pro Tick, ob ein Modul-Keybind gedruickt wurde, und toggled dann.
     */
    @EventListener
    public void nebula$onClientTick(TickEvent.Client event) {
        MinecraftClient client = event.client;
        for (Module module : modules) {
            KeyBinding keyBinding = module.getKeyBinding();
            if (keyBinding != null) {
                while (keyBinding.wasPressed()) {
                    // Drain queued presses in menus, never toggle while editing UI/chat.
                    if (client.currentScreen == null && client.player != null) {
                        module.toggle();
                        ChatOutput.sendLine(client, ChatOutput.moduleToggledText(module));
                    }
                }
            }
        }
    }
}
