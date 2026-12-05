package dev.nebula.util;

/**
 * Einfacher Timer fuer CPS-/Intervall-Logik (basiert auf
 * {@link System#currentTimeMillis()}). Laeuft ausschliesslich auf dem
 * Client-Thread.
 */
public class Timer {
    private long lastUseTime;
    private long multipliedDelay;

    /**
     * @return {@code true}, wenn seit dem letzten Aufruf mindestens
     *         {@code delayMs} Millisekunden vergangen sind (setzt zuruck).
     */
    public boolean isDelayed(long delayMs) {
        long now = System.currentTimeMillis();
        if (now - lastUseTime >= delayMs + multipliedDelay) {
            lastUseTime = now;
            multipliedDelay = 0;
            return true;
        }
        return false;
    }

    public long getElapsed() {
        return System.currentTimeMillis() - lastUseTime;
    }

    public long getElapsed(long delayMs) {
        return Math.max(0, delayMs - getElapsed());
    }

    public void reset() {
        lastUseTime = 0;
        multipliedDelay = 0;
    }

    public void setDelay(long delayMs) {
        this.multipliedDelay = delayMs;
    }

    public void stop() {
        lastUseTime = Long.MIN_VALUE / 4;
    }
}