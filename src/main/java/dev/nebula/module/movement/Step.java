package dev.nebula.module.movement;

import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.MoveEvent;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/**
 * Step: wenn der Spieler vorwaerts laeuft und horizontal blockiert wird
 * (Bewegungs-Stall), wird er um die Step-Hoehe angehoben.
 *
 * <p>Einfache Implementierung ueber Positions-Vergleich pro Tick - ohne
 * Accessor auf interne Kollisions-Felder.</p>
 */
public class Step extends Module {
    private final DoubleSetting stepHeight = reg(new DoubleSetting("StepHeight",
            "Anhebungshoehe in Bloecken", 0.6, 0.1, 2.0));

    private Vec3d lastPosition;
    private boolean lastForward;

    public Step() {
        super("Step", "Stufen automatisch hoch (wenn blockiert)", Category.MOVEMENT);
    }

    @EventListener
    public void nebula$onMove(MoveEvent event) {
        if (event.client.player == null) {
            return;
        }
        lastPosition = new Vec3d(event.client.player.getX(), event.client.player.getY(), event.client.player.getZ());
        lastForward = event.input.forward();
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (client.player == null || lastPosition == null) {
            return;
        }
        if (!lastForward || !client.player.isOnGround() || client.player.getAbilities().flying) {
            return;
        }
        double dx = client.player.getX() - lastPosition.x;
        double dz = client.player.getZ() - lastPosition.z;
        double horizontalMove = Math.sqrt(dx * dx + dz * dz);
        // Fast keine horizontale Bewegung, obwohl vorwaerts gedrueckt wird => blockiert.
        if (horizontalMove < 0.003) {
            client.player.setPosition(client.player.getX(),
                    client.player.getY() + stepHeight.doubleValue(), client.player.getZ());
        }
    }
}