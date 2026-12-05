package dev.nebula.module.movement;

import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.C2SPacketEvent;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.EnumSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

/**
 * Verhindert Fallschaden.
 *
 * <p>Modus {@link Mode#PACKET} (Standard): korrigiert das {@code onGround}-Flag
 * in ausgehenden Bewegungs-Paketen, waehrend man faellt - der Server sieht
 * dadurch "on ground" und rechnet keinen Fallschaden. Modus {@link Mode#CLIENT}:
 * setzt nur client-seitig {@code fallDistance} zurueck (rein kosmetisch, der
 * Server damaged weiterhin).</p>
 */
public class NoFall extends Module {
    public enum Mode {
        PACKET,
        CLIENT
    }

    private final EnumSetting<Mode> mode = reg(new EnumSetting<>("Mode",
            "PACKET korrigiert C2S-Pakete, CLIENT ist nur kosmetisch", Mode.PACKET, Mode.values()));

    public NoFall() {
        super("NoFall", "Verhindert Fallschaden", Category.MOVEMENT);
    }

    @EventListener
    public void nebula$onC2SPacket(C2SPacketEvent event) {
        if (mode.enumValue() != Mode.PACKET) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.player.getAbilities().flying) {
            return;
        }
        if (!(event.getPacket() instanceof PlayerMoveC2SPacket packet) || packet.isOnGround()) {
            return;
        }
        if (client.player.fallDistance < 3.0 || client.player.isGliding()) {
            return;
        }
        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();
        float yaw = client.player.getYaw();
        float pitch = client.player.getPitch();
        boolean horizontalCollision = packet.horizontalCollision();
        PlayerMoveC2SPacket replacement = switch (packet) {
            case PlayerMoveC2SPacket.Full ignored -> new PlayerMoveC2SPacket.Full(
                    x, y, z, yaw, pitch, true, horizontalCollision);
            case PlayerMoveC2SPacket.PositionAndOnGround ignored -> new PlayerMoveC2SPacket.PositionAndOnGround(
                    new Vec3d(x, y, z), true, horizontalCollision);
            case PlayerMoveC2SPacket.LookAndOnGround ignored -> new PlayerMoveC2SPacket.LookAndOnGround(
                    yaw, pitch, true, horizontalCollision);
            case PlayerMoveC2SPacket.OnGroundOnly ignored -> new PlayerMoveC2SPacket.OnGroundOnly(
                    true, horizontalCollision);
            default -> null;
        };
        if (replacement != null) {
            event.setCancelled(true);
            event.setReplacementPacket(replacement);
        }
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (mode.enumValue() == Mode.CLIENT && client.player != null) {
            client.player.fallDistance = 0.0;
        }
    }
}