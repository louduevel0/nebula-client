package dev.nebula.core.event.events;

import dev.nebula.core.event.Event;
import net.minecraft.client.MinecraftClient;

/**
 * Tick-Events.
 *
 * <p>{@link Client} wird zu Beginn eines Client-Ticks gefeuert, {@link End}
 * dessen Ende. Die Dispatches erfolgen von den Fabric-Events
 * {@code ClientTickEvents.START_CLIENT_TICK} bzw. {@code END_CLIENT_TICK}.</p>
 */
public final class TickEvent {
    private TickEvent() {
    }

    public static final class Client extends Event {
        public final MinecraftClient client;

        public Client(MinecraftClient client) {
            this.client = client;
        }
    }

    public static final class End extends Event {
        public final MinecraftClient client;

        public End(MinecraftClient client) {
            this.client = client;
        }
    }
}