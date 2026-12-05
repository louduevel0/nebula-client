package dev.nebula.setting;

/**
 * Integer-Setting mit Min/Max-Clamping.
 *
 * <p>{@code setValueFromString} akzeptiert dezimale Werte sowie Hex-Werte
 * mit {@code 0x}-Praefix oder {@code #}-Praefix (fuer Farbangaben).</p>
 */
public class IntegerSetting extends Setting<Integer> {
    private final int min;
    private final int max;

    public IntegerSetting(String name, String description, int defaultValue, int min, int max) {
        super(name, description, clamp(defaultValue, min, max));
        this.min = min;
        this.max = max;
    }

    public int intValue() {
        return getValue();
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public boolean setValueFromString(String input) {
        if (input == null) {
            return false;
        }
        String trimmed = input.trim();
        try {
            int parsed;
            if (trimmed.startsWith("0x") || trimmed.startsWith("0X")) {
                parsed = Integer.parseUnsignedInt(trimmed.substring(2), 16);
            } else if (trimmed.startsWith("#")) {
                parsed = (int) (Long.parseLong(trimmed.substring(1), 16) & 0xFFFFFFL);
            } else {
                parsed = Integer.parseInt(trimmed);
            }
            setValue(clamp(parsed, min, max));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String getTypeName() {
        return "int[" + min + "-" + max + "]";
    }
}