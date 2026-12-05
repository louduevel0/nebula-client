package dev.nebula.module.misc;

import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.S2CPacketEvent;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.DamageTiltS2CPacket;

/**
 * AntiBlind: neutralisiert Blendung client-seitig.
 *
 * <p>{@code RemoveEffect} entfernt den Blindness-Effekt jedes Tick (damit
 * verschwindet auch der Schwarz-Screen). {@code CancelDamageTilt} verwirft
 * zusaetzlich Damage-Tilt-Pakete, waehrend man blind ist.</p>
 */
public class AntiBlind extends Module {
    private final BooleanSetting removeEffect = reg(new BooleanSetting("RemoveEffect",
            "Entfernt den Blindness-Effekt client-seitig", true));
    private final BooleanSetting cancelDamageTilt = reg(new BooleanSetting("CancelDamageTilt",
            " verwirft Damage-Tilt-Pakete waehrend Blendung", false));

    public AntiBlind() {
        super("AntiBlind", "Neutralisiert Blindness-Effekte", Category.MISC);
    }

    @EventListener
    public void nebula$onS2CPacket(S2CPacketEvent event) {
        if (!cancelDamageTilt.booleanValue()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        if (event.getPacket() instanceof DamageTiltS2CPacket
                && client.player.hasStatusEffect(StatusEffects.BLINDNESS)) {
            event.setCancelled(true);
        }
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (removeEffect.booleanValue() && client.player != null
                && client.player.hasStatusEffect(StatusEffects.BLINDNESS)) {
            client.player.removeStatusEffect(StatusEffects.BLINDNESS);
        }
    }
}