package dev.nebula.core.event.events;

import dev.nebula.core.event.CancellableEvent;
import net.minecraft.network.packet.Packet;

/**
 * Wird vor der Verarbeitung jedes empfangenen S2C-Pakets gefeuert (Mixin auf
 * {@code ClientConnection.channelRead0}). Ist das Event gecancelt, wird das
 * Paket verworfen (z. B. Velocity, das Velocity-Sync-Pakete verschluckt).
 */
public final class S2CPacketEvent extends CancellableEvent {
    private final Packet<?> packet;

    public S2CPacketEvent(Packet<?> packet) {
        this.packet = packet;
    }

    public Packet<?> getPacket() {
        return packet;
    }
}