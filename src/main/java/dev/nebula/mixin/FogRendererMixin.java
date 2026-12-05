package dev.nebula.mixin;

import net.minecraft.client.render.fog.FogModifier;
import net.minecraft.client.render.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/**
 * Accessor fuer interne Fog-Statik von {@code FogRenderer} (fuer NoFog):
 * <ul>
 *   <li>{@code fogEnabled}: globales An/Ausschalten von Nebel,</li>
 *   <li>{@code FOG_MODIFIERS}: Liste der Fog-Modifikatoren (u. a. fuer
 *       Wassernebel).</li>
 * </ul>
 */
@Mixin(FogRenderer.class)
public interface FogRendererMixin {
    @Accessor("fogEnabled")
    static boolean nebula$isFogEnabled() {
        throw new AssertionError("Mixin nicht angewendet");
    }

    @Accessor("fogEnabled")
    static void nebula$setFogEnabled(boolean enabled) {
        throw new AssertionError("Mixin nicht angewendet");
    }

    @Accessor("FOG_MODIFIERS")
    static List<FogModifier> nebula$getFogModifiers() {
        throw new AssertionError("Mixin nicht angewendet");
    }
}