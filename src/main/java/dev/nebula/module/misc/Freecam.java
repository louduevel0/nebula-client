package dev.nebula.module.misc;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import dev.nebula.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.util.math.Vec3d;

/**
 * Freecam (einfach): versetzt den Spieler in einen creative-artigen
 * Flugmodus (invulnerable + allowFlying + flying) und stellt Position,
 * Rotation, Velocity und Faehigkeiten beim Deaktivieren wieder her.
 *
 * <p>Bewusst simpel: keine separate Camera-Entity, keine Spline/Mathematik -
 * die vanilla-Steuerung (Sprung/Schleichend) moved den "Kamera"-Koerper frei.
 * Auf(streng)en Servern kann Rubber-Banding auftreten.</p>
 */
public class Freecam extends Module {
    private final DoubleSetting speed = reg(new DoubleSetting("Speed",
            "Fluggeschwindigkeits-Faktor", 1.0, 0.1, 5.0));
    private final BooleanSetting restoreState = reg(new BooleanSetting("RestoreState",
            "Stellt Position/Rotation/Velocity beim Deaktivieren wieder her", true));

    private Vec3d savedPosition;
    private Vec3d savedVelocity;
    private float savedYaw;
    private float savedPitch;
    private float savedHeadYaw;
    private float savedBodyYaw;
    private double savedFallDistance;
    private boolean savedInvulnerable;
    private boolean savedFlying;
    private boolean savedAllowFlying;
    private boolean savedCreativeMode;
    private float savedFlySpeed;
    private float savedWalkSpeed;

    public Freecam() {
        super("Freecam", "Einfacher Freecam ueber Flug Faehigkeiten", Category.MISC);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        savedPosition = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
        savedVelocity = client.player.getVelocity();
        savedYaw = client.player.getYaw();
        savedPitch = client.player.getPitch();
        savedHeadYaw = client.player.headYaw;
        savedBodyYaw = client.player.bodyYaw;
        savedFallDistance = client.player.fallDistance;

        PlayerAbilities abilities = client.player.getAbilities();
        savedInvulnerable = abilities.invulnerable;
        savedFlying = abilities.flying;
        savedAllowFlying = abilities.allowFlying;
        savedCreativeMode = abilities.creativeMode;
        savedFlySpeed = abilities.getFlySpeed();
        savedWalkSpeed = abilities.getWalkSpeed();

        abilities.invulnerable = true;
        abilities.allowFlying = true;
        abilities.creativeMode = true;
        abilities.flying = true;
        abilities.setFlySpeed((float) (0.05 * speed.doubleValue()));
        client.player.sendAbilitiesUpdate();
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !restoreState.booleanValue() || savedPosition == null) {
            return;
        }
        PlayerAbilities abilities = client.player.getAbilities();
        abilities.invulnerable = savedInvulnerable;
        abilities.flying = savedFlying;
        abilities.allowFlying = savedAllowFlying;
        abilities.creativeMode = savedCreativeMode;
        abilities.setFlySpeed(savedFlySpeed);
        abilities.setWalkSpeed(savedWalkSpeed);

        client.player.setPosition(savedPosition);
        client.player.setYaw(savedYaw);
        client.player.setPitch(savedPitch);
        client.player.headYaw = savedHeadYaw;
        client.player.bodyYaw = savedBodyYaw;
        client.player.fallDistance = savedFallDistance;
        client.player.setVelocity(savedVelocity);
        client.player.sendAbilitiesUpdate();

        savedPosition = null;
        savedVelocity = null;
    }
}