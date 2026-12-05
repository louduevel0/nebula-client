package dev.nebula.module.render;

import dev.nebula.mixin.GameOptionsMixin;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import dev.nebula.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/**
 * FullBright: maximiert die Gamma-Option und (optional) entfernt Darkness-/
 * Nachtvision-Effekte. Reine Client-Effekte, keine UI.
 */
public class FullBright extends Module {
    private final DoubleSetting gamma = reg(new DoubleSetting("Gamma",
            "Ziel-Gamma-Wert (vanilla-Slider endet bei 1.0)", 1.0, 0.1, 1.0));
    private final BooleanSetting removeDarkness = reg(new BooleanSetting("RemoveDarkness",
            "Entfernt den Darkness-Effekt client-seitig", true));
    private final BooleanSetting nightVision = reg(new BooleanSetting("NightVision",
            "Aktiviert Nachtsicht, solange das Modul an ist", false));

    private double savedGamma = -1.0;
    private boolean addedNightVision;

    public FullBright() {
        super("FullBright", "Maximale Helldigkeit (Gamma + Effekte)", Category.RENDER);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            savedGamma = getGammaOption(client).getValue();
            getGammaOption(client).setValue(gamma.doubleValue());
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && savedGamma >= 0.0) {
            getGammaOption(client).setValue(savedGamma);
            savedGamma = -1.0;
        }
        if (addedNightVision && client != null && client.player != null) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            addedNightVision = false;
        }
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (client.player == null) {
            return;
        }
        // Gamma kann durch Options-Sync zurueckgesetzt werden - jedes Mal erzwingen.
        var gammaOption = getGammaOption(client);
        if (Math.abs(gammaOption.getValue() - gamma.doubleValue()) > 0.001) {
            gammaOption.setValue(gamma.doubleValue());
        }
        if (removeDarkness.booleanValue() && client.player.hasStatusEffect(StatusEffects.DARKNESS)) {
            client.player.removeStatusEffect(StatusEffects.DARKNESS);
        }
        if (nightVision.booleanValue()) {
            if (!client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                client.player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 20 * 60, 0, false, false));
                addedNightVision = true;
            }
        } else if (addedNightVision) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            addedNightVision = false;
        }
    }

    private net.minecraft.client.option.SimpleOption<Double> getGammaOption(MinecraftClient client) {
        return ((GameOptionsMixin) (Object) client.options).nebula$getGammaOption();
    }
}