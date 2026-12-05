package dev.nebula.module.movement;

import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.MoveEvent;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.DoubleSetting;
import dev.nebula.setting.EnumSetting;
import net.minecraft.util.math.Vec3d;

/**
 * Erhoeht die Bewegungsgeschwindigkeit, indem die horizontale Velocity pro
 * Tick skaliert wird (solange eine Bewegungs-Taste gedrueckt ist).
 *
 * <p>Hinweis: Auf starken Anti-Speed-Servern kann Rubber-Banding auftreten -
 * die Skalarierung bleibt absichtlich einfach gehalten.</p>
 */
public class Speed extends Module {
    public enum Mode {
        GROUND,
        AIR,
        BOTH
    }

    private final DoubleSetting multiplier = reg(new DoubleSetting("Multiplier",
            "Geschwindigkeits-Faktor (1.0 = vanilla)", 1.5, 1.0, 5.0));
    private final EnumSetting<Mode> mode = reg(new EnumSetting<>("Mode",
            "Wann beschleunigt wird", Mode.GROUND, Mode.values()));

    public Speed() {
        super("Speed", "Erhoeht die Laufgeschwindigkeit", Category.MOVEMENT);
    }

    @EventListener
    public void nebula$onMove(MoveEvent event) {
        if (event.client.player == null) {
            return;
        }
        boolean onGround = event.client.player.isOnGround();
        boolean applies = mode.enumValue() == Mode.BOTH
                || (mode.enumValue() == Mode.GROUND && onGround)
                || (mode.enumValue() == Mode.AIR && !onGround);
        if (!applies) {
            return;
        }
        boolean moving = event.input.forward() || event.input.backward()
                || event.input.left() || event.input.right();
        if (!moving) {
            return;
        }
        Vec3d velocity = event.client.player.getVelocity();
        event.client.player.setVelocity(velocity.x * multiplier.doubleValue(),
                velocity.y, velocity.z * multiplier.doubleValue());
    }
}