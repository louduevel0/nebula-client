package dev.nebula.module.combat;

import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.DamageEvent;
import dev.nebula.core.event.events.S2CPacketEvent;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.EnumSetting;
import dev.nebula.util.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;

/**
 * Reduziert Knockback.
 *
 * <p>Modus {@link Mode#FULL}: verschluckt das Velocity-Sync-Paket
 * ({@code EntityVelocityUpdateS2CPacket}) des Spielers komplett.
 * Modus {@link Mode#PARTIAL}: daempft die Geschwindigkeit fuer wenige Ticks
 * nach einem Treffer, statt das Paket zu verwerfen.</p>
 */
public class Velocity extends Module {
    public enum Mode {
        FULL,
        PARTIAL
    }

    private final EnumSetting<Mode> mode = reg(new EnumSetting<>("Mode",
            "FULL verschluckt Velocity-Pakete, PARTIAL daempft sie", Mode.FULL, Mode.values()));

    private final Timer damageTimer = new Timer();
    private int dampTicks;

    public Velocity() {
        super("Velocity", "Reduziert Knockback (vollstaendig oder teilweise)", Category.COMBAT);
    }

    @EventListener
    public void nebula$onS2CPacket(S2CPacketEvent event) {
        if (mode.enumValue() != Mode.FULL) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket velocityPacket
                && velocityPacket.getEntityId() == client.player.getId()) {
            event.setCancelled(true);
        }
    }

    @EventListener
    public void nebula$onDamage(DamageEvent event) {
        if (mode.enumValue() != Mode.PARTIAL) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (event.entity == client.player) {
            dampTicks = 6;
            damageTimer.reset();
        }
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (mode.enumValue() != Mode.PARTIAL || client.player == null) {
            return;
        }
        if (dampTicks > 0) {
            dampTicks--;
            Vec3d velocity = client.player.getVelocity();
            client.player.setVelocity(velocity.x, velocity.y * 0.6, velocity.z);
        }
    }
}