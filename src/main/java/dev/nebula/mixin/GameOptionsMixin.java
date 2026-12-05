package dev.nebula.mixin;

import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor fuer die Gamma-Option von {@code GameOptions} (fuer FullBright).
 */
@Mixin(GameOptions.class)
public interface GameOptionsMixin {
    @Accessor("gamma")
    SimpleOption<Double> nebula$getGammaOption();
}