package dev.nebula.setting;

import java.util.Locale;

/**
 * Boolean-Setting. Akzeptiert true/false, 1/0, on/off, yes/no (case-insensitive).
 */
public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public boolean booleanValue() {
        return getValue();
    }

    @Override
    public boolean setValueFromString(String input) {
        if (input == null) {
            return false;
        }
        String normalized = input.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "true", "1", "on", "yes", "enabled", "an" -> {
                setValue(true);
                yield true;
            }
            case "false", "0", "off", "no", "disabled", "aus" -> {
                setValue(false);
                yield true;
            }
            default -> false;
        };
    }

    @Override
    public String getTypeName() {
        return "boolean";
    }
}