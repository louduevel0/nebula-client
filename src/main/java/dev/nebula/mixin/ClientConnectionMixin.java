package dev.nebula.mixin;

import dev.nebula.core.NebulaCore;
import dev.nebula.core.event.events.S2CPacketEvent;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hook in {@code ClientConnection.channelRead0}: feuert das
 * {@link S2CPacketEvent} vor der Verarbeitung empfangener Pakete. Gecancelte
 * Pakete werden verworfen (z. B. Velocity verschluckt Velocity-Syncs).
 */
@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V",
            at = @At("HEAD"), cancellable = true)
    private void nebula$onChannelRead0(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
        NebulaCore core = NebulaCore.get();
        if (core == null) {
            return;
        }
        S2CPacketEvent event = new S2CPacketEvent(packet);
        core.eventBus().fire(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}