package dev.nebula.module.movement;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import dev.nebula.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.util.math.Vec3d;

/**
 * Fliegen per Simple-Ability-Manipulation ({@code allowFlying} +
 * {@code flying} + aufwaerts/abwaerts ueber Sprung-/Schleichtaste).
 *
 * <p>Bewusst einfach gehalten: Auf Servern MIT Anti-Flug-Pruefung fuehrt das
 * zu Rubber-Banding/Kicks. Das Modul ist damit "nach Minecraft-Rechten nur
 * erlaubt, wenn keine Anti-Flug-Pruefung laeuft" - das ist so dokumentiert
 * und wird nicht uminterpreted.</p>
 */
public class Flight extends Module {
    private final DoubleSetting speed = reg(new DoubleSetting("Speed",
            "Vertikale Geschwindigkeit in Bloeckern pro Tick", 0.15, 0.01, 1.0));
    private final BooleanSetting hover = reg(new BooleanSetting("Hover",
            "Vertikale Geschwindigkeit ohne Eingabe auf 0 setzen (Schweben)", true));

    public Flight() {
        super("Flight", "Einfaches Fliegen (nur ohne Anti-Flug-Pruefung)", Category.MOVEMENT);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            PlayerAbilities abilities = client.player.getAbilities();
            abilities.allowFlying = true;
            abilities.flying = true;
            client.player.sendAbilitiesUpdate();
        }
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (client.player == null) {
            return;
        }
        PlayerAbilities abilities = client.player.getAbilities();
        if (!abilities.allowFlying || !abilities.flying) {
            abilities.allowFlying = true;
            abilities.flying = true;
            client.player.sendAbilitiesUpdate();
        }
        double vertical = 0.0;
        if (client.options.jumpKey.isPressed()) {
            vertical += speed.doubleValue();
        }
        if (client.options.sneakKey.isPressed()) {
            vertical -= speed.doubleValue();
        }
        Vec3d velocity = client.player.getVelocity();
        if (vertical != 0.0) {
            client.player.setVelocity(velocity.x, vertical, velocity.z);
        } else if (hover.booleanValue() && velocity.y != 0.0) {
            client.player.setVelocity(velocity.x, 0.0, velocity.z);
        }
    }
}