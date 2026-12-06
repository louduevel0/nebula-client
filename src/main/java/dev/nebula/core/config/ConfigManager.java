package dev.nebula.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nebula.NebulaClient;
import dev.nebula.module.Module;
import dev.nebula.module.ModuleManager;
import dev.nebula.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;

/**
 * Speichert und laedt Module + Settings als JSON (Gson) unter
 * {@code config/<clientname>/config.json}.
 */
public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path configFile;
    private double uiScale = 1.75;
    private double clickGuiScale = 1.25;
    private final java.util.Map<String, UiWindowConfig> uiWindows = new LinkedHashMap<>();
    private boolean uiAnimations = true;

    public double getUiScale() {
        return uiScale;
    }

    public double getClickGuiScale() {
        return clickGuiScale;
    }

    public void setClickGuiScale(double value) {
        clickGuiScale = Double.isFinite(value) ? Math.clamp(value, 1, 2.5) : 1.25;
    }

    public UiWindowConfig windowState(String category) {
        return uiWindows.computeIfAbsent(category, key -> new UiWindowConfig());
    }

    public void resetWindowLayout() {
        uiWindows.clear();
    }

    public void setUiScale(double value) {
        uiScale = Double.isFinite(value) ? Math.clamp(value, 1.0, 2.5) : 1.75;
    }

    public boolean areUiAnimationsEnabled() {
        return uiAnimations;
    }

    public void setUiAnimationsEnabled(boolean enabled) {
        uiAnimations = enabled;
    }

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
            setUiScale(config.uiScale);
            setClickGuiScale(config.clickGuiScale);
            if (config.uiWindows != null) {
                config.uiWindows.forEach((key, value) -> {
                    if (value != null) uiWindows.put(key, value);
                });
            }
            uiAnimations = config.uiAnimations;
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
                if (moduleConfig.keyBind != null && module.getKeyBinding() != null) {
                    try {
                        module.getKeyBinding().setBoundKey(InputUtil.fromTranslationKey(moduleConfig.keyBind));
                    } catch (IllegalArgumentException exception) {
                        NebulaClient.LOGGER.warn("Ungueltige Tastenbelegung fuer {}", module.getName());
                    }
                }
                module.setEnabled(moduleConfig.enabled);
                applied++;
            }
            KeyBinding.updateKeysByCode();
            NebulaClient.LOGGER.info("Config geladen ({} Module angewendet) von {}", applied, configFile);
        } catch (Exception e) {
            NebulaClient.LOGGER.error("Config laden fehlgeschlagen: {}", configFile, e);
        }
    }

    /**
     * Speichert alle registrierten Module mit Toggle-State und Settings.
     */
    public boolean save(ModuleManager moduleManager) {
        try {
            ClientConfig config = new ClientConfig();
            config.uiScale = uiScale;
            config.clickGuiScale = clickGuiScale;
            config.uiWindows.putAll(uiWindows);
            config.uiAnimations = uiAnimations;
            for (Module module : moduleManager.getModules()) {
                ModuleConfig moduleConfig = new ModuleConfig();
                moduleConfig.enabled = module.isEnabled();
                if (module.getKeyBinding() != null) {
                    moduleConfig.keyBind = module.getKeyBinding().getBoundKeyTranslationKey();
                }
                LinkedHashMap<String, String> settings = new LinkedHashMap<>();
                for (Setting<?> setting : module.getSettings()) {
                    settings.put(setting.getName().toLowerCase(java.util.Locale.ROOT),
                            String.valueOf(setting.getValue()));
                }
                moduleConfig.settings = settings;
                config.modules.put(module.getName(), moduleConfig);
            }
            Files.createDirectories(configFile.getParent());
            Path temporary = configFile.resolveSibling("config.json.tmp");
            Files.writeString(temporary, GSON.toJson(config));
            try {
                Files.move(temporary, configFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, configFile, StandardCopyOption.REPLACE_EXISTING);
            }
            NebulaClient.LOGGER.info("Config gespeichert: {}", configFile);
            return true;
        } catch (Exception e) {
            NebulaClient.LOGGER.error("Config speichern fehlgeschlagen: {}", configFile, e);
            return false;
        }
    }
}
