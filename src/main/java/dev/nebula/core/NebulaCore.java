package dev.nebula.core;

import dev.nebula.command.ClientCommandManager;
import dev.nebula.core.config.ConfigManager;
import dev.nebula.core.event.EventBus;
import dev.nebula.module.ModuleManager;

/**
 * Zentraler Holder fuer alle Kern-Systeme des Clients.
 *
 * <p>Wird einmalig bei der Client-Initialisierung erzeugt und statisch
 * ueber {@link #get()} bereitgestellt.</p>
 */
public final class NebulaCore {
    private static NebulaCore instance;

    private final EventBus eventBus;
    private final ModuleManager moduleManager;
    private final ConfigManager configManager;
    private final ClientCommandManager commandManager;

    public NebulaCore() {
        if (instance != null) {
            throw new IllegalStateException("NebulaCore wurde bereits initialisiert");
        }
        this.eventBus = new EventBus();
        this.moduleManager = new ModuleManager();
        this.configManager = new ConfigManager();
        this.commandManager = new ClientCommandManager(this);
        instance = this;
    }

    public static NebulaCore get() {
        return instance;
    }

    public EventBus eventBus() {
        return eventBus;
    }

    public ModuleManager moduleManager() {
        return moduleManager;
    }

    public ConfigManager configManager() {
        return configManager;
    }

    public ClientCommandManager commandManager() {
        return commandManager;
    }
}