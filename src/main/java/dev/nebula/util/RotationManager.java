package dev.nebula.util;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Rotations-Logik fuer server-seitige Dinge (Angriffe, Interaktionen).
 *
 * <p>Modi (siehe auch Modul "NoRotate"):</p>
 * <ul>
 *   <li>{@link Mode#FULL}: yaw, pitch, headYaw und bodyYaw werden gesetzt
 *       (Sicht + Server-Rotation drehen mit).</li>
 *   <li>{@link Mode#HEAD}: nur Kopf-Rotation (headYaw) folgt dem Ziel -
 *       "NoRotate" fuer Koerper und Server-Richtung.</li>
 *   <li>{@link Mode#SMOOTH}: wie FULL, aber interpoliert (max. Grad/Tick).</li>
 * </ul>
 */
public final class RotationManager {
    public enum Mode {
        FULL,
        HEAD,
        SMOOTH
    }

    private RotationManager() {
    }

    /**
     * Rotate den Spieler Richtung Ziel.
     *
     * @param player           lokaler Spieler
     * @param target           Weltpunkt (z. B. Augenposition des Ziels)
     * @param mode             Rotations-Modus
     * @param maxDegreesPerTick max. Drehung pro Tick fuer {@link Mode#SMOOTH}
     */
    public static void lookAt(ClientPlayerEntity player, Vec3d target, Mode mode, double maxDegreesPerTick) {
        Vec3d eyes = player.getEyePos();
        double deltaX = target.x - eyes.x;
        double deltaY = target.y - eyes.y;
        double deltaZ = target.z - eyes.z;
        double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

        float targetYaw = McUtils.wrapDegrees180((float) (Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0));
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
        targetPitch = Math.max(-90.0f, Math.min(90.0f, targetPitch));

        switch (mode) {
            case HEAD -> {
                player.headYaw = targetYaw;
                player.lastHeadYaw = targetYaw;
            }
            case SMOOTH -> {
                float maxYawStep = (float) Math.max(1.0, maxDegreesPerTick);
                float yaw = player.getYaw();
                float pitch = player.getPitch();
                float newYaw = yaw + Math.max(-maxYawStep, Math.min(maxYawStep,
                        McUtils.angleDifference(yaw, targetYaw)));
                float newPitch = pitch + Math.max(-maxYawStep, Math.min(maxYawStep,
                        McUtils.angleDifference(pitch, targetPitch)));
                applyFull(player, newYaw, newPitch);
            }
            case FULL -> applyFull(player, targetYaw, targetPitch);
        }
    }

    private static void applyFull(ClientPlayerEntity player, float yaw, float pitch) {
        yaw = McUtils.wrapDegrees180(yaw);
        pitch = Math.max(-90.0f, Math.min(90.0f, pitch));
        player.setYaw(yaw);
        player.setPitch(pitch);
        player.bodyYaw = yaw;
        player.headYaw = yaw;
        // Interpolations-Grenzen mitsetzen, damit der Kopf nicht nachzieht (Snap).
        player.lastBodyYaw = yaw;
        player.lastHeadYaw = yaw;
    }
}