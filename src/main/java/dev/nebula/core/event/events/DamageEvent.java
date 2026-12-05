package dev.nebula.core.event.events;

import dev.nebula.core.event.Event;
import net.minecraft.entity.Entity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

/**
 * Wird gefeuert, wenn der lokale Spieler Schaden durch einen
 * {@code EntityDamageS2CPacket} erleidet (Mixin auf
 * {@code ClientPlayNetworkHandler.onEntityDamage}).
 */
public final class DamageEvent extends Event {
    public final Entity entity;
    public final RegistryEntry<net.minecraft.entity.damage.DamageType> damageType;
    @Nullable
    public final Vec3d sourcePosition;

    public DamageEvent(Entity entity, RegistryEntry<net.minecraft.entity.damage.DamageType> damageType,
                       @Nullable Vec3d sourcePosition) {
        this.entity = entity;
        this.damageType = damageType;
        this.sourcePosition = sourcePosition;
    }
}