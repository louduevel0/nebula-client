package dev.nebula.core.event;

/**
 * Basis fuer alle Events des Nebula-Event-Busses.
 *
 * <p>Alle Events werden ausschliesslich auf dem Client-Thread gefeuert
 * (Render-/Tick-/Netzwerk-Callbacks von Minecraft bzw. Fabric).</p>
 */
public abstract class Event {
}