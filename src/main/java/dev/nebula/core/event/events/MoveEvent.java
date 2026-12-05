package dev.nebula.core.event.events;

import dev.nebula.core.event.Event;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.PlayerInput;

/**
 * Wird zu Beginn jedes Client-Spieler-Ticks gefeuert (Mixin auf
 * {@code ClientPlayerEntity.tick}), bevor die Bewegung verarbeitet wird.
 * Traegt den aktuellen Eingabe-Zustand ({@link PlayerInput}) des Spielers.
 */
public final class MoveEvent extends Event {
    public final MinecraftClient client;
    public final PlayerInput input;

    public MoveEvent(MinecraftClient client, PlayerInput input) {
        this.client = client;
        this.input = input;
    }
}