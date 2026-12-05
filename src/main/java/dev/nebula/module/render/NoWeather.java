package dev.nebula.module.render;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;

/**
 * NoWeather: unterdrueckt Regen-/Schnee-Darstellung client-seitig, indem die
 * Wetter-Gradienten des Client-Worlds permanent auf 0 gesetzt werden.
 * (Regen-/Schnee-Partikel spawnen nur bei Gradient > 0.)
 */
public class NoWeather extends Module {
    private final BooleanSetting clearRain = reg(new BooleanSetting("ClearRain",
            "Setzt den Regen-Gradienten auf 0 (Regen + Schnee verschwinden)", true));
    private final BooleanSetting clearThunder = reg(new BooleanSetting("ClearThunder",
            "Setzt den Gewitter-Gradienten auf 0 (keine Blitz-Blitzseher)", true));

    public NoWeather() {
        super("NoWeather", "Regen/Schnee client-seitig ausblenden", Category.RENDER);
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (client.world == null) {
            return;
        }
        if (clearRain.booleanValue()) {
            client.world.setRainGradient(0.0f);
        }
        if (clearThunder.booleanValue()) {
            client.world.setThunderGradient(0.0f);
        }
    }
}