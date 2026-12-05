package dev.nebula.module.player;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;

/**
 * FastPlace: entfernt die Block-Platzierungs-Cooldown-Verzoegerung.
 *
 * <p>Die eigentliche Arbeit macht {@code ClientPlayerEntityMixin}, das pro Tick
 * {@code itemUseCooldown} zuruecksetzt, wenn dieses Modul aktiv ist. Das Modul
 * existiert damit als Command-toggelbare Einheit mit eigenem Setting.</p>
 */
public class FastPlace extends Module {
    private final BooleanSetting resetCooldown = reg(new BooleanSetting("ResetCooldown",
            "Setzt itemUseCooldown pro Tick zurueck (Sofort-Platzieren)", true));

    public FastPlace() {
        super("FastPlace", "Platziert Blöcke ohne Platzierungs-Verzögerung", Category.PLAYER);
    }

    public boolean shouldResetCooldown() {
        return resetCooldown.booleanValue();
    }
}