package dev.nebula.module;

import dev.nebula.core.NebulaCore;
import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.TickEvent;
import dev.nebula.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Basis eines Moduls: Name, Beschreibung, Kategorie, Toggle-State und Settings.
 *
 * <p>Module werden ausschliesslich per Command (oder Keybind) ein- und
 * ausgeschaltet. beim Aktivieren registriert sich das Modul selbst auf dem
 * Event-Bus, beim Deaktivieren wieder ab.</p>
 */
public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final Map<String, Setting<?>> settings = new LinkedHashMap<>();
    private boolean enabled;
    private KeyBinding keyBinding;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    /**
     * Registriert ein Setting beim Modul (Schluessel = Name, kleingeschrieben).
     */
    protected <T extends Setting<?>> T reg(T setting) {
        settings.put(setting.getName().toLowerCase(Locale.ROOT), setting);
        return setting;
    }

    public Setting<?> getSetting(String key) {
        return settings.get(key.toLowerCase(Locale.ROOT));
    }

    public Collection<Setting<?>> getSettings() {
        return List.copyOf(settings.values());
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean state) {
        if (enabled == state) {
            return;
        }
        enabled = state;
        if (state) {
            NebulaCore.get().eventBus().register(this);
            onEnable();
        } else {
            onDisable();
            NebulaCore.get().eventBus().unregister(this);
        }
    }

    /**
     * Wird aufgerufen, wenn das Modul aktiviert wird (nach Bus-Registrierung).
     */
    protected void onEnable() {
    }

    /**
     * Wird aufgerufen, wenn das Modul deaktiviert wird (vor Bus-Deregistrierung).
     */
    protected void onDisable() {
    }

    /**
     * Standard-Tick-Hook. Die Basisklasse lauscht auf {@link TickEvent.Client}
     * und ruft diese Methode nur auf, wenn das Modul aktiv ist.
     */
    @EventListener
    public void nebula$onClientTick(TickEvent.Client event) {
        if (enabled) {
            tick(event.client);
        }
    }

    protected void tick(MinecraftClient client) {
    }

    public KeyBinding getKeyBinding() {
        return keyBinding;
    }

    public void attachKeyBinding(KeyBinding keyBinding) {
        this.keyBinding = keyBinding;
    }
}