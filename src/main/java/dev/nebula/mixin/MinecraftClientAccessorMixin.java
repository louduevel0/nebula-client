package dev.nebula.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor fuer das private Feld {@code itemUseCooldown} von
 * {@code MinecraftClient} (fuer FastPlace).
 *
 * <p>Hinweis: In 1.21.11 liegt der Item-Nutzungs-Cooldown nicht mehr auf
 * {@code ClientPlayerEntity}, sondern direkt auf {@code MinecraftClient}
 * (verifiziert per javap/mappings: field_1752 in class_310).</p>
 *
 * <p>Bewusst als Interface-Accessor statt {@code @Shadow}-Feld: nur
 * Annotation-Stringwerte (z. B. {@code "itemUseCooldown"}) werden beim
 * Remappping zur intermediaries-Umgebung sauber umbenannt - bloße
 * {@code @Shadow}-Feld-Deklarationen bleiben im Remap-Jar unter dem
 * yarn-Namen stehen und koennten in der Produktion (intermediary-Runtime)
 * nicht mehr am Zielfeld angeschlossen werden.</p>
 */
@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessorMixin {
    @Accessor("itemUseCooldown")
    int nebula$getItemUseCooldown();

    @Accessor("itemUseCooldown")
    void nebula$setItemUseCooldown(int value);
}