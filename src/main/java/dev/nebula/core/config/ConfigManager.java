package dev.nebula.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nebula.NebulaClient;
import dev.nebula.module.Module;
import dev.nebula.module.ModuleManager;
import dev.nebula.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;

/**
 * Speichert und laedt Module + Settings als JSON (Gson) unter
 * {@code config/<clientname>/config.json}.
 */
public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path configFile;

    public ConfigManager() {
        this.configFile = FabricLoader.getInstance()
                .getConfigDir()
                .resolve(NebulaClient.MOD_ID)
                .resolve("config.json");
    }

    public Path getConfigFile() {
        return configFile;
    }

    /**
     * Laedt die Config (falls vorhanden) und wendet sie auf die Module an:
     * zuerst die Settings, dann der Toggle-State.
     */
    public void load(ModuleManager moduleManager) {
        if (!Files.exists(configFile)) {
            NebulaClient.LOGGER.info("Keine Config unter {} - Defaults werden verwendet", configFile);
            return;
        }
        try {
            ClientConfig config = GSON.fromJson(Files.readString(configFile), ClientConfig.class);
            if (config == null || config.modules == null) {
                return;
            }
            int applied = 0;
            for (var entry : config.modules.entrySet()) {
                Module module = moduleManager.findModule(entry.getKey());
                ModuleConfig moduleConfig = entry.getValue();
                if (module == null || moduleConfig == null) {
                    continue;
                }
                if (moduleConfig.settings != null) {
                    for (var settingEntry : moduleConfig.settings.entrySet()) {
                        Setting<?> setting = module.getSetting(settingEntry.getKey());
                        if (setting != null && settingEntry.getValue() != null) {
                            if (!setting.setValueFromString(settingEntry.getValue())) {
                                NebulaClient.LOGGER.warn("Setting {}.#{} hatte ungueltigen Wert '{}'",
                                        module.getName(), settingEntry.getKey(), settingEntry.getValue());
                            }
                        }
                    }
                }
                module.setEnabled(moduleConfig.enabled);
                applied++;
            }
            NebulaClient.LOGGER.info("Config geladen ({} Module angewendet) von {}", applied, configFile);
        } catch (Exception e) {
            NebulaClient.LOGGER.error("Config laden fehlgeschlagen: {}", configFile, e);
        }
    }

    /**
     * Speichert alle registrierten Module mit Toggle-State und Settings.
     */
    public void save(ModuleManager moduleManager) {
        try {
            ClientConfig config = new ClientConfig();
            for (Module module : moduleManager.getModules()) {
                ModuleConfig moduleConfig = new ModuleConfig();
                moduleConfig.enabled = module.isEnabled();
                LinkedHashMap<String, String> settings = new LinkedHashMap<>();
                for (Setting<?> setting : module.getSettings()) {
                    settings.put(setting.getName().toLowerCase(java.util.Locale.ROOT),
                            String.valueOf(setting.getValue()));
                }
                moduleConfig.settings = settings;
                config.modules.put(module.getName(), moduleConfig);
            }
            Files.createDirectories(configFile.getParent());
            Files.writeString(configFile, GSON.toJson(config));
            NebulaClient.LOGGER.info("Config gespeichert: {}", configFile);
        } catch (Exception e) {
            NebulaClient.LOGGER.error("Config speichern fehlgeschlagen: {}", configFile, e);
        }
    }
}