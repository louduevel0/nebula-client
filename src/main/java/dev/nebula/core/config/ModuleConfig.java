package dev.nebula.core.config;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Config-Eintrag eines einzelnen Moduls: Toggle-State + alle Settings.
 */
public class ModuleConfig {
    public boolean enabled;
    public String keyBind;
    public Map<String, String> settings = new LinkedHashMap<>();
}
