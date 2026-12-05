package dev.nebula.mixin;

import dev.nebula.core.NebulaCore;
import dev.nebula.core.event.events.MoveEvent;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hook in {@code ClientPlayerEntity.tick}:
 * <ul>
 *   <li>feuert das {@link MoveEvent} (Eingabe-Zustand) vor der Movement-Verarbeitung,</li>
 *   <li>setzt fuer das Modul FastPlace den Item-Nutzungs-Cooldown zurueck
 *       (schnelles Platzieren).</li>
 * </ul>
 *
 * <p>Der Zugriff auf {@code itemUseCooldown} erfolgt ueber den
 * {@link MinecraftClientAccessorMixin}-Interface-Accessor (das Feld liegt
 * in 1.21.11 auf {@code MinecraftClient}, nicht auf dem Spieler; nicht per
 * {@code @Shadow}-Feld), damit die Referenz im remappten Jar korrekt am
 * Zielfeld angeschlossen bleibt.</p>
 */
@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void nebula$onTickHead(CallbackInfo ci) {
        NebulaCore core = NebulaCore.get();
        if (core == null) {
            return;
        }
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && self.input != null) {
            core.eventBus().fire(new MoveEvent(client, self.input.playerInput));
        }
        Module fastPlace = core.moduleManager().findModule("FastPlace");
        if (fastPlace != null && fastPlace.isEnabled() && client != null) {
            Object setting = fastPlace.getSetting("resetcooldown");
            if (setting instanceof BooleanSetting booleanSetting && booleanSetting.booleanValue()) {
                MinecraftClientAccessorMixin accessor =
                        (MinecraftClientAccessorMixin) (Object) client;
                if (accessor.nebula$getItemUseCooldown() > 0) {
                    accessor.nebula$setItemUseCooldown(0);
                }
            }
        }
    }
}