package dev.nebula.module.render;

import dev.nebula.mixin.FogRendererMixin;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.EnumSetting;
import dev.nebula.setting.ModeStringSetting;
import net.minecraft.client.render.fog.FogModifier;
import net.minecraft.client.render.fog.WaterFogModifier;

import java.util.ArrayList;
import java.util.List;

/**
 * NoFog: schaltet Nebel client-seitig ab.
 *
 * <p>Modus {@code FULL}: das statische {@code FogRenderer.fogEnabled}-Flag
 * wird deaktiviert. Modus {@code WATER}: nur die Wasser-Nebel-Modifikatoren
 * werden aus der Fog-Modifikatoren-Liste entfernt (beim Deaktivieren
 * wieder eingefuegt).</p>
 */
public class NoFog extends Module {
    public enum Mode {
        FULL,
        WATER
    }

    private final EnumSetting<Mode> mode = reg(new EnumSetting<>("Mode",
            "FULL = kompletter Fog aus, WATER = nur Wassernebel", Mode.FULL, Mode.values()));

    private final List<FogModifier> removedModifiers = new ArrayList<>();
    private boolean fogWasEnabled;

    public NoFog() {
        super("NoFog", "Nebel client-seitig deaktivieren", Category.RENDER);
    }

    @Override
    protected void onEnable() {
        if (mode.enumValue() == Mode.FULL) {
            fogWasEnabled = FogRendererMixin.nebula$isFogEnabled();
            FogRendererMixin.nebula$setFogEnabled(false);
        } else {
            List<FogModifier> modifiers = FogRendererMixin.nebula$getFogModifiers();
            removedModifiers.clear();
            var iterator = modifiers.iterator();
            while (iterator.hasNext()) {
                FogModifier modifier = iterator.next();
                if (modifier instanceof WaterFogModifier) {
                    removedModifiers.add(modifier);
                    iterator.remove();
                }
            }
        }
    }

    @Override
    protected void onDisable() {
        if (mode.enumValue() == Mode.FULL) {
            if (fogWasEnabled) {
                FogRendererMixin.nebula$setFogEnabled(true);
            }
            fogWasEnabled = false;
        } else if (!removedModifiers.isEmpty()) {
            List<FogModifier> modifiers = FogRendererMixin.nebula$getFogModifiers();
            // Wasser-Nebel gehort an den Anfang der Modifikatoren-Kette.
            for (int i = removedModifiers.size() - 1; i >= 0; i--) {
                modifiers.add(i, removedModifiers.get(i));
            }
            removedModifiers.clear();
        }
    }
}