package dev.nebula.module.combat;

import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.MoveEvent;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import dev.nebula.setting.DoubleSetting;
import dev.nebula.setting.EnumSetting;
import dev.nebula.setting.IntegerSetting;
import dev.nebula.util.McUtils;
import dev.nebula.util.RotationManager;
import dev.nebula.util.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * greift automatischEntities in Reichweite an.
 *
 * <p>Die eigentlichen Schlaege gehen ueber {@code ClientPlayerInteractionManager
 * .attackEntity} + Hand-Swing (kein client-seitiger Damage, Server entscheidet).</p>
 */
public class KillAura extends Module {
    public enum Mode {
        SINGLE,
        MULTIPLE
    }

    public enum Priority {
        DISTANCE,
        HEALTH
    }

    private final DoubleSetting range = reg(new DoubleSetting("Range", "Reichweite in Bloecken", 3.75, 2.0, 6.0));
    private final IntegerSetting cps = reg(new IntegerSetting("CPS", "Anschlaege pro Sekunde", 12, 1, 20));
    private final EnumSetting<Mode> mode = reg(new EnumSetting<>("Mode", "Angriffs-Modus", Mode.SINGLE, Mode.values()));
    private final EnumSetting<Priority> priority = reg(new EnumSetting<>("Priority",
            "Ziel-Prioritaet", Priority.DISTANCE, Priority.values()));
    private final BooleanSetting silentRotation = reg(new BooleanSetting("SilentRotation",
            "Nur Kopf rotieren (NoRotate fuer Koerper/Server-Rotation)", true));

    private final Timer timer = new Timer();

    public KillAura() {
        super("KillAura", "Greift automatisch gegnerische Entities in Reichweite an", Category.COMBAT);
    }

    @EventListener
    public void nebula$onMove(MoveEvent event) {
        // Hook gehalten fuer spaitere Erweiterung (z. B. Inputabhaengigkeit).
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }
        if (!timer.isDelayed((long) (1000.0 / cps.intValue()))) {
            return;
        }
        ClientPlayerEntity player = client.player;
        List<LivingEntity> targets = findTargets(client, player);
        if (targets.isEmpty()) {
            return;
        }
        int maxAttacks = mode.enumValue() == Mode.SINGLE ? 1 : 3;
        RotationManager.Mode rotationMode = silentRotation.booleanValue()
                ? RotationManager.Mode.HEAD
                : RotationManager.Mode.FULL;
        for (int i = 0; i < Math.min(maxAttacks, targets.size()); i++) {
            LivingEntity target = targets.get(i);
            client.interactionManager.attackEntity(player, target);
            player.swingHand(Hand.MAIN_HAND);
            RotationManager.lookAt(player, target.getEyePos(), rotationMode, 0);
        }
    }

    private List<LivingEntity> findTargets(MinecraftClient client, ClientPlayerEntity player) {
        Box searchBox = player.getBoundingBox().expand(range.doubleValue());
        List<Entity> found = client.world.getOtherEntities(player, searchBox,
                entity -> McUtils.isValidTarget(entity, player));
        List<LivingEntity> targets = new ArrayList<>();
        for (Entity entity : found) {
            if (entity instanceof LivingEntity living && McUtils.isValidTarget(entity, player)) {
                targets.add(living);
            }
        }
        if (priority.enumValue() == Priority.HEALTH) {
            targets.sort(Comparator.comparingDouble(LivingEntity::getHealth));
        } else {
            targets.sort(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(player)));
        }
        return targets;
    }
}