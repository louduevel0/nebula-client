package dev.nebula.setting;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * ModeString-Setting: ein Wert aus einer feste Menge erlaubter Strings.
 * Nuetzlich fuer benannte Modi, die keine Java-Enums sind (z. B.Rotations-Presets).
 * Parsing case-insensitive; gespeichert wird die kanonische Schreibweise.
 */
public class ModeStringSetting extends Setting<String> {
    private final Set<String> allowed;

    public ModeStringSetting(String name, String description, String defaultValue, String... allowedValues) {
        super(name, description, defaultValue);
        this.allowed = new LinkedHashSet<>();
        for (String value : allowedValues) {
            this.allowed.add(value);
        }
    }

    public Set<String> getAllowed() {
        return Set.copyOf(allowed);
    }

    @Override
    public boolean setValueFromString(String input) {
        if (input == null) {
            return false;
        }
        String normalized = input.trim().toLowerCase(Locale.ROOT);
        for (String value : allowed) {
            if (value.toLowerCase(Locale.ROOT).equals(normalized)) {
                setValue(value);
                return true;
            }
        }
        return false;
    }

    @Override
    public String getTypeName() {
        return "mode" + allowed;
    }
}