package dev.nebula.setting;

/**
 * Double-Setting mit Min/Max-Clamping.
 */
public class DoubleSetting extends Setting<Double> {
    private final double min;
    private final double max;

    public DoubleSetting(String name, String description, double defaultValue, double min, double max) {
        super(name, description, clamp(defaultValue, min, max));
        this.min = min;
        this.max = max;
    }

    public double doubleValue() {
        return getValue();
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public boolean setValueFromString(String input) {
        if (input == null) {
            return false;
        }
        try {
            setValue(clamp(Double.parseDouble(input.trim()), min, max));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String getTypeName() {
        return "double[" + min + "-" + max + "]";
    }
}