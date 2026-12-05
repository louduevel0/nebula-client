package dev.nebula.module.player;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.DoubleSetting;
import dev.nebula.setting.EnumSetting;
import dev.nebula.util.RotationManager;

/**
 * NoRotate: zentrale Rotations-Einstellungen ("Rotation-Sets") fuer alle
 * Module, die server-seitige Rotationen nutzen (z. B. KillAura).
 *
 * <p>Modi:</p>
 * <ul>
 *   <li>{@link RotationManager.Mode#FULL}: vollste Rotation (Blick + KOerper),</li>
 *   <li>{@link RotationManager.Mode#HEAD}: nur Kopf - "NoRotate" fuer den
 *       Rest (kein sichtbarer Koerper-/Server-Dreher),</li>
 *   <li>{@link RotationManager.Mode#SMOOTH}: interpolierte Rotation mit
 *       {@code SmoothSpeed} Grad/Tick.</li>
 * </ul>
 *
 * <p>Solange das Modul aktiv ist, liefert {@link #currentMode()} die
 * Konfiguration fuer andere Module; KillAura ueberschreibt per eigenem
 * {@code SilentRotation}-Setting.</p>
 */
public class NoRotate extends Module {
    private final EnumSetting<RotationManager.Mode> mode = reg(new EnumSetting<>("Mode",
            "Globaler Rotations-Modus", RotationManager.Mode.FULL, RotationManager.Mode.values()));
    private final DoubleSetting smoothSpeed = reg(new DoubleSetting("SmoothSpeed",
            "Max. Rotations-Gerade pro Tick (SMOOTH-Modus)", 45.0, 5.0, 180.0));

    public NoRotate() {
        super("NoRotate", "Rotations-Einstellungen (FULL/HEAD/SMOOTH) fuer Combat-Module", Category.PLAYER);
    }

    public RotationManager.Mode currentMode() {
        return isEnabled() ? mode.enumValue() : RotationManager.Mode.FULL;
    }

    public double currentSmoothSpeed() {
        return smoothSpeed.doubleValue();
    }
}