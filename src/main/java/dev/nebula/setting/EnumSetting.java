package dev.nebula.setting;

import java.util.Locale;

/**
 * Enum-Setting. Parsing erfolgt case-insensitive ueber die Enum-Konstanten-Namen.
 *
 * @param <E> Enum-Typ
 */
public class EnumSetting<E extends Enum<E>> extends Setting<E> {
    private final E[] values;

    @SafeVarargs
    public EnumSetting(String name, String description, E defaultValue, E... values) {
        super(name, description, defaultValue);
        this.values = values;
    }

    public E enumValue() {
        return getValue();
    }

    public E[] getValues() {
        return values;
    }

    @Override
    public boolean setValueFromString(String input) {
        if (input == null) {
            return false;
        }
        String normalized = input.trim().toUpperCase(Locale.ROOT);
        for (E value : values) {
            if (value.name().toUpperCase(Locale.ROOT).equals(normalized)) {
                setValue(value);
                return true;
            }
        }
        return false;
    }

    @Override
    public String getTypeName() {
        StringBuilder builder = new StringBuilder("enum[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(values[i].name());
        }
        return builder.append(']').toString();
    }
}