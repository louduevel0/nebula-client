package dev.nebula.mixin;

import dev.nebula.core.NebulaCore;
import dev.nebula.core.event.events.AttackEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hook in {@code PlayerEntity.attack}: feuert das {@link AttackEvent} und
 * erlaubt das Abbrechen des Angriffs client-seitig.
 */
@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void nebula$onAttack(Entity target, CallbackInfo ci) {
        NebulaCore core = NebulaCore.get();
        if (core == null) {
            return;
        }
        AttackEvent event = new AttackEvent(target);
        core.eventBus().fire(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}