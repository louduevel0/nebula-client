package dev.nebula.core.config;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JSON-Spiegel der komplette Client-Config unter {@code config/nebula/config.json}.
 *
 * <p>Settings werden als Strings gespeichert und beim Laden ueber
 * {@code Setting.setValueFromString} typgewahrt geparst.</p>
 */
public class ClientConfig {
    public Map<String, ModuleConfig> modules = new LinkedHashMap<>();
}