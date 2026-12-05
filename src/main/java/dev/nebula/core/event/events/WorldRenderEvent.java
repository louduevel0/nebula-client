package dev.nebula.core.event.events;

import dev.nebula.core.event.Event;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;

/**
 * World-Render-Event. Wird pro gerendertem Frame nach dem Rendern der Entities
 * (Fabric: {@code WorldRenderEvents.AFTER_ENTITIES}) gefeuert.
 *
 * <p>Dient z. B. dem ESP-Modul als Hook fuer World-Space-Geometrie. Kein
 * UI/Overlay-Callback - reines Welt-Rendering.</p>
 */
public final class WorldRenderEvent extends Event {
    public final WorldRenderContext context;

    public WorldRenderEvent(WorldRenderContext context) {
        this.context = context;
    }
}