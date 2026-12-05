package dev.nebula.mixin;

import dev.nebula.core.NebulaCore;
import dev.nebula.core.event.events.C2SPacketEvent;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hook in {@code ClientCommonNetworkHandler.sendPacket}: feuert das
 * {@link C2SPacketEvent} vor dem Senden. Ist das Event gecancelt, wird das
 * Originalpaket nicht gesendet; ein ggf. gesetztes Ersatzpaket wird direkt
 * ueber die Verbindung geschickt (z. B. NoFall mit korrigiertem onGround).
 *
 * <p>Der Zugriff auf die {@code connection}-Referenz erfolgt ueber den
 * {@link ClientCommonNetworkHandlerAccessorMixin}-Interface-Accessor (nicht
 * per { @Shadow}-Feld), damit die Referenz im remappten Jar korrekt
 * am Zielfeld angeschlossen bleibt.</p>
 */
@Mixin(ClientCommonNetworkHandler.class)
public class ClientCommonNetworkHandlerMixin {
    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
    private void nebula$onSendPacket(Packet<?> packet, CallbackInfo ci) {
        NebulaCore core = NebulaCore.get();
        if (core == null) {
            return;
        }
        C2SPacketEvent event = new C2SPacketEvent(packet);
        core.eventBus().fire(event);
        if (event.isCancelled()) {
            ci.cancel();
            if (event.getReplacementPacket() != null) {
                ((ClientCommonNetworkHandlerAccessorMixin) (Object) this)
                        .nebula$getConnection()
                        .send(event.getReplacementPacket());
            }
        }
    }
}