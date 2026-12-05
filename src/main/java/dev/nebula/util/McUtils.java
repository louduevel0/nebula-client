package dev.nebula.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Kleine Sammelstelle fuer wiederkehrende Berechnungen.
 */
public final class McUtils {
    private McUtils() {
    }

    /**
     * Normalisiert einen Winkel auf (-180, 180].
     */
    public static float wrapDegrees180(float angle) {
        float wrapped = angle % 360.0f;
        if (wrapped <= -180.0f) {
            wrapped += 360.0f;
        } else if (wrapped > 180.0f) {
            wrapped -= 360.0f;
        }
        return wrapped;
    }

    public static double wrapDegrees180(double angle) {
        return wrapDegrees180((float) angle);
    }

    /**
     * Differenz zweier Winkel auf (-180, 180].
     */
    public static float angleDifference(float from, float to) {
        return wrapDegrees180(to - from);
    }

    /**
     * Linear interpolate zwischen zwei Winkeln ueber die kuerzeste Direction.
     */
    public static float lerpAngle(float from, float to, float delta) {
        return wrapDegrees180(from + angleDifference(from, to) * delta);
    }

    /**
     * Prueft, ob eine Entity gueltiges KillAura-/ESP-Ziel ist.
     */
    public static boolean isValidTarget(Entity entity, Entity self) {
        return entity != null
                && entity != self
                && !entity.isRemoved()
                && entity.isAlive()
                && !entity.isSpectator()
                && entity instanceof LivingEntity living
                && living.getHealth() > 0.0f;
    }

    public static boolean isPlayer(Entity entity) {
        return entity instanceof PlayerEntity;
    }

    public static String entityName(Entity entity) {
        return entity.getName().getString();
    }

    /**
     * Position (Mitte) einer Entity.
     */
    public static Vec3d centerOf(Entity entity) {
        return entity.getBoundingBox().getCenter();
    }

    public static MinecraftClient client() {
        return MinecraftClient.getInstance();
    }
}