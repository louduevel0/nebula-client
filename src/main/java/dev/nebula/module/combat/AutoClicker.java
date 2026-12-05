package dev.nebula.module.combat;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import dev.nebula.setting.IntegerSetting;
import dev.nebula.util.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Simuliert Mausklicks mit konfigurierbarer CPS.
 *
 * <p>Standardmaessig nur aktiv, solange die Angriffstaste gedrueckt wird;
 * angegriffen wird, worauf das Fadenkreuz zeigt.</p>
 */
public class AutoClicker extends Module {
    private final IntegerSetting cps = reg(new IntegerSetting("CPS", "Klicks pro Sekunde", 12, 1, 20));
    private final BooleanSetting whileAttacking = reg(new BooleanSetting("OnlyWhileAttacking",
            "Nur klikken, solange die Angriffstaste gedrueckt ist", true));

    private final Timer timer = new Timer();

    public AutoClicker() {
        super("AutoClicker", "Simuliert automatisch Mausklicks mit der eingestellten CPS", Category.COMBAT);
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) {
            return;
        }
        if (whileAttacking.booleanValue() && !client.options.attackKey.isPressed()) {
            return;
        }
        if (!timer.isDelayed((long) (1000.0 / cps.intValue()))) {
            return;
        }
        HitResult hitResult = client.crosshairTarget;
        if (hitResult instanceof EntityHitResult entityHitResult
                && entityHitResult.getEntity() instanceof LivingEntity target
                && target.isAlive() && !target.isRemoved()) {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }
}