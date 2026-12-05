package dev.nebula.module.render;

import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.WorldRenderEvent;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.EnumSetting;
import dev.nebula.setting.IntegerSetting;
import dev.nebula.util.McUtils;
import dev.nebula.util.RenderHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ESP/Entity-Highlight - "nur als Logik":
 *
 * <ul>
 *   <li>Modus {@link Mode#GLOW} (Standard,zuverlaessig): markiert Ziel-Entities
 *       mit dem vanilla-Glow-Effekt (sieht durch Waende hindurch).</li>
 *   <li>Modus {@link Mode#LINES} (experimentell): zusaetzlich Welt-Linien-Boxen
 *       via {@code RenderPipelines.LINES} + {@code RenderLayer} im
 *       World-Render-Event (kein UI-Overlay).</li>
 * </ul>
 */
public class EntityHighlight extends Module {
    public enum Mode {
        GLOW,
        LINES
    }

    public enum Targets {
        ALL,
        PLAYERS,
        MONSTERS,
        ANIMALS
    }

    private final EnumSetting<Mode> mode = reg(new EnumSetting<>("Mode",
            "GLOW = vanilla glow outline, LINES = zusaetzliche Welt-Linien-Boxen", Mode.GLOW, Mode.values()));
    private final IntegerSetting range = reg(new IntegerSetting("Range", "Reichweite in Bloecken", 64, 8, 128));
    private final EnumSetting<Targets> targets = reg(new EnumSetting<>("Targets",
            "Welche Entity-Typen hervorgehoben werden", Targets.ALL, Targets.values()));
    private final IntegerSetting maxEntities = reg(new IntegerSetting("MaxEntities",
            "Maximal highlightbare Entities", 64, 1, 128));
    private final IntegerSetting color = reg(new IntegerSetting("Color",
            "Linien-Farbe als 0xRRGGBB (LINES-Modus)", 0xFF3030, 0, 0xFFFFFF));

    private final List<Entity> highlighted = new ArrayList<>();
    private final Map<Entity, Boolean> previousGlowState = new HashMap<>();

    public EntityHighlight() {
        super("ESP", "Highlightet Entities (Glow-Outline oder Linien-Boxen)", Category.RENDER);
    }

    @Override
    protected void onDisable() {
        clearHighlights();
    }

    @Override
    protected void tick(MinecraftClient client) {
        clearHighlights();
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            return;
        }
        double maxDistanceSquared = (double) range.intValue() * range.intValue();
        List<Entity> candidates = new ArrayList<>();
        for (Entity entity : world.getEntities()) {
            if (!McUtils.isValidTarget(entity, client.player)) {
                continue;
            }
            if (!matchesTargetFilter(entity)) {
                continue;
            }
            if (entity.squaredDistanceTo(client.player) > maxDistanceSquared) {
                continue;
            }
            candidates.add(entity);
        }
        candidates.sort(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(client.player)));
        int limit = Math.min(maxEntities.intValue(), candidates.size());
        for (int i = 0; i < limit; i++) {
            Entity entity = candidates.get(i);
            if (mode.enumValue() == Mode.GLOW && entity instanceof LivingEntity living) {
                previousGlowState.put(entity, living.isGlowing());
                if (!living.isGlowing()) {
                    living.setGlowing(true);
                }
            }
            highlighted.add(entity);
        }
    }

    @EventListener
    public void nebula$onWorldRender(WorldRenderEvent event) {
        if (mode.enumValue() != Mode.LINES || highlighted.isEmpty()) {
            return;
        }
        int lineColor = color.intValue();
        for (Entity entity : highlighted) {
            if (!entity.isRemoved()) {
                RenderHelper.drawEntityBox(event.context, entity, lineColor);
            }
        }
    }

    private boolean matchesTargetFilter(Entity entity) {
        return switch (targets.enumValue()) {
            case ALL -> true;
            case PLAYERS -> entity instanceof PlayerEntity;
            case MONSTERS -> entity instanceof Monster;
            case ANIMALS -> entity instanceof AnimalEntity;
        };
    }

    private void clearHighlights() {
        for (Entity entity : highlighted) {
            if (entity instanceof LivingEntity living) {
                Boolean wasGlowing = previousGlowState.get(entity);
                // Nur wieder zuruecksetzen, wenn wir den Glow selbst gesetzt haben.
                if (wasGlowing != null && !wasGlowing && living.isGlowing()) {
                    living.setGlowing(false);
                }
            }
        }
        highlighted.clear();
        previousGlowState.clear();
    }
}