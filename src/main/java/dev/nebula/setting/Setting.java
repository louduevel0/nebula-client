package dev.nebula.setting;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Basis eines typisierten Settings mit Value-Changed-Callback.
 *
 * @param <T> Typ des Werts
 */
public abstract class Setting<T> {
    private final String name;
    private final String description;
    private final T defaultValue;
    private T value;
    private final List<Consumer<T>> changeCallbacks = new ArrayList<>();

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public T getValue() {
        return value;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public void setValue(T newValue) {
        if (Objects.equals(this.value, newValue)) {
            return;
        }
        this.value = newValue;
        for (Consumer<T> callback : List.copyOf(changeCallbacks)) {
            callback.accept(newValue);
        }
    }

    public void reset() {
        setValue(defaultValue);
    }

    /**
     * Registry fuer Value-Changed-Callbacks (werden bei jeder echten
     * Wertaeenderung aufgerufen).
     */
    public void onChange(Consumer<T> callback) {
        if (callback != null) {
            changeCallbacks.add(callback);
        }
    }

    /**
     * Parst einen String-Wert (z. B. aus der Config oder aus einem Command)
     * und setzt ihn. subclasses validieren und clampen.
     *
     * @return {@code true}, wenn der Wert gueltig war und uebernommen wurde
     */
    public abstract boolean setValueFromString(String input);

    /**
     * Kurzer Typ-Name fuer die Chat-Ausgabe (z. B. "boolean", "int", "enum[A,B]").
     */
    public abstract String getTypeName();

    @Override
    public String toString() {
        return name + "=" + value;
    }
}