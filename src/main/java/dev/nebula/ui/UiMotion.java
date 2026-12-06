package dev.nebula.ui;

import dev.nebula.core.NebulaCore;

/** Time-based motion: consistent at low FPS and disabled by the FX preference. */
final class UiMotion {
    private UiMotion() { }

    static boolean enabled() {
        return NebulaCore.get().configManager().areUiAnimationsEnabled();
    }

    static float progress(long start, double durationMs) {
        if (!enabled()) return 1;
        float linear = (float) Math.clamp((System.nanoTime() - start) / (durationMs * 1_000_000), 0, 1);
        return 1 - (float) Math.pow(1 - linear, 3);
    }

    static float approach(float current, float target, double seconds) {
        return enabled() ? current + (target - current) * (1 - (float) Math.exp(-16 * seconds)) : target;
    }

    static int blend(int first, int second, float amount) {
        int color = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (first >>> shift) & 255;
            int b = (second >>> shift) & 255;
            color |= Math.round(a + (b - a) * amount) << shift;
        }
        return color;
    }
}
