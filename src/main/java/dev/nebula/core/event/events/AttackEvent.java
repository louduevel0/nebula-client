package dev.nebula.core.event.events;

import dev.nebula.core.event.CancellableEvent;
import net.minecraft.entity.Entity;

/**
 * Wird gefeuert, wenn ein Spieler eine Entity angreift (Mixin auf
 * {@code PlayerEntity.attack}). Kann abgebrochen werden, um den Angriff
 * client-seitig zu unterbinden.
 */
public final class AttackEvent extends CancellableEvent {
    public final Entity target;

    public AttackEvent(Entity target) {
        this.target = target;
    }
}