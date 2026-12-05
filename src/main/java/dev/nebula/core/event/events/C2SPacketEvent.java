package dev.nebula.core.event.events;

import dev.nebula.core.event.CancellableEvent;
import net.minecraft.network.packet.Packet;
import org.jetbrains.annotations.Nullable;

/**
 * Wird vor dem Senden jedes C2S-Pakets gefeuert (Mixin auf
 * {@code ClientCommonNetworkHandler.sendPacket}).
 *
 * <p>Ist das Event gecancelt, wird das Originalpaket nicht gesendet. Ueber
 * {@link #setReplacementPacket(Packet)} kann ein Ersatzpaket gesetzt werden,
 * das stattdessen direkt an die Verbindung gesendet wird (z. B. NoFall, das
 * {@code onGround}-Flag korrigiert).</p>
 */
public final class C2SPacketEvent extends CancellableEvent {
    private final Packet<?> packet;
    @Nullable
    private Packet<?> replacementPacket;

    public C2SPacketEvent(Packet<?> packet) {
        this.packet = packet;
    }

    public Packet<?> getPacket() {
        return packet;
    }

    @Nullable
    public Packet<?> getReplacementPacket() {
        return replacementPacket;
    }

    public void setReplacementPacket(@Nullable Packet<?> replacementPacket) {
        this.replacementPacket = replacementPacket;
    }
}