package dev.nebula.module.misc;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import dev.nebula.setting.DoubleSetting;
import dev.nebula.setting.IntegerSetting;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * PearlEscape: Beim Werfen einer Ender-Perle aus einer engen Stelle
 * (z. B. 1x1/2x1-Obsidian-Loch in einer Hoehle) landet man in Vanilla
 * entweder immer noch eingeklemmt oder erstickt an der Wand. Dieses Modul
 * korrigiert die Landung automatisch:
 *
 * <ol>
 *   <li>beobachtet eine vom eigenen Spieler geworfene {@link EnderPearlEntity},</li>
 *   <li>wartet, bis die Perle verschwunden ist (Landung/Teleport),</li>
 *   <li>prueft, ob der Spieler danach immer noch "eingeklemmt" ist
 *       (kein Himmelueberblick - obsidian/stein darueber),</li>
 *   <li>sucht die naechste behbare Position MIT Himmelueberblick innerhalb
 *       des Radius und fliegt den Spieler dorthin (temporaere Flug-Abilities,
 *       velocity-basiert - dieselbe Strategie wie das Flight-Modul),</li>
 *   <li>stellt Position (Snap), Abilitys und fallDistance wieder her.</li>
 * </ol>
 *
 * <p>Caveat: Der Flug escape nutzt velocity-Manipulation; auf Servern mit
 * strenger Movement-/Anti-Fly-Pruefung kann es rubber-banden (siehe
 * README).</p>
 */
public class PearlEscape extends Module {
    private final IntegerSetting radius = reg(new IntegerSetting("Radius",
            "Maximale Suchdistanz fuer eine Position draussen in Bloecken", 16, 4, 64));
    private final BooleanSetting onlyWhenEnclosed = reg(new BooleanSetting("OnlyWhenEnclosed",
            "Nur entkommen, wenn nach der Perle kein Himmelueberblick mehr besteht", true));
    private final BooleanSetting resetFall = reg(new BooleanSetting("ResetFall",
            "Setzt fallDistance nach dem Entkommen zurueck (kein Fallschaden)", true));
    private final DoubleSetting speed = reg(new DoubleSetting("Speed",
            "Fluggeschwindigkeit waehrend des Entkommens", 0.6, 0.1, 2.0));

    /** Wie viele freie Blöcke ueber dem Kopf gelten als "draussen". */
    private static final int OPEN_ABOVE_NEEDED = 4;
    /** Maximale Wartezeit auf Perlen-Laandung nach dem Wurf (ms). */
    private static final long PEARL_TIMEOUT_MS = 10_000;
    /** Verzoegerung nach dem Verschwinden der Perle vor der Bewertung (ms). */
    private static final long RESOLVE_DELAY_MS = 300;
    /** Maximalle Flugdauer des Escape-Versuchs in Ticks. */
    private static final int ESCAPE_TIMEOUT_TICKS = 200;

    private boolean pearlSeen;
    private long pearlThrownAt;
    private long resolveAt;
    private boolean pendingResolve;

    private boolean escaping;
    private int escapeTicks;
    private Vec3d escapeTarget;

    private boolean savedAllowFlying;
    private boolean savedFlying;
    private float savedFlySpeed;

    public PearlEscape() {
        super("PearlEscape", "Entkommt automatisch aus engen Loechern nach einem Ender-Perlen-Wurf", Category.MISC);
    }

    @Override
    protected void onDisable() {
        resetState();
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            resetState();
            return;
        }

        // 1) Eigene, geworfene Perle beobachten.
        boolean pearlPresent = false;
        for (var entity : client.world.getEntities()) {
            if (entity instanceof EnderPearlEntity pearl
                    && !pearl.isRemoved()
                    && pearl.getOwner() == client.player) {
                pearlPresent = true;
                break;
            }
        }
        if (pearlPresent && !pearlSeen) {
            pearlThrownAt = System.currentTimeMillis();
        }
        boolean justLanded = pearlSeen && !pearlPresent
                && System.currentTimeMillis() - pearlThrownAt < PEARL_TIMEOUT_MS;
        pearlSeen = pearlPresent;

        // 2) Kurze Verzögerung abwarten (Teleport-Pakete), dann bewerten.
        if (justLanded && !pendingResolve && !escaping) {
            pendingResolve = true;
            resolveAt = System.currentTimeMillis() + RESOLVE_DELAY_MS;
        }
        if (pendingResolve && !escaping && System.currentTimeMillis() >= resolveAt) {
            pendingResolve = false;
            if (!onlyWhenEnclosed.booleanValue() || !hasSkyAccess(client.world, client.player.getBlockPos())) {
                Vec3d target = findEscapePosition(client);
                if (target != null) {
                    beginEscape(client, target);
                }
            }
        }

        // 3) Escape-Flug zum Ziel.
        if (escaping && escapeTarget != null) {
            escapeTicks++;
            Vec3d position = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
            Vec3d toTarget = escapeTarget.subtract(position);
            double distance = toTarget.length();
            if (distance < 1.2 || escapeTicks >= ESCAPE_TIMEOUT_TICKS) {
                finishEscape(client, distance < 1.2);
                return;
            }
            Vec3d direction = toTarget.normalize().multiply(speed.doubleValue());
            double upward = escapeTarget.y > position.y + 0.5 ? 0.08 : 0.0;
            client.player.setVelocity(direction.x, direction.y + upward, direction.z);
        }
    }

    private void beginEscape(MinecraftClient client, Vec3d target) {
        PlayerAbilities abilities = client.player.getAbilities();
        savedAllowFlying = abilities.allowFlying;
        savedFlying = abilities.flying;
        savedFlySpeed = abilities.getFlySpeed();

        abilities.allowFlying = true;
        abilities.flying = true;
        abilities.setFlySpeed((float) Math.max(0.05, speed.doubleValue()));
        client.player.sendAbilitiesUpdate();

        escaping = true;
        escapeTicks = 0;
        escapeTarget = target;
    }

    private void finishEscape(MinecraftClient client, boolean arrived) {
        if (arrived && escapeTarget != null) {
            client.player.setPosition(escapeTarget.x, escapeTarget.y, escapeTarget.z);
            client.player.setVelocity(0.0, 0.0, 0.0);
        }
        PlayerAbilities abilities = client.player.getAbilities();
        abilities.allowFlying = savedAllowFlying;
        abilities.flying = savedFlying;
        abilities.setFlySpeed(savedFlySpeed);
        client.player.sendAbilitiesUpdate();
        if (resetFall.booleanValue()) {
            client.player.fallDistance = 0.0;
        }
        resetState();
    }

    private void resetState() {
        pearlSeen = false;
        pendingResolve = false;
        escaping = false;
        escapeTicks = 0;
        escapeTarget = null;
    }

    /**
     * Prueft, ob von der given Position aus "Himmel" sichtbar ist: sind ueber
     * dem Kopf genug freie Blöcke (kein festes Dach), gilt die Position als
     * draussen.
     */
    private boolean hasSkyAccess(World world, BlockPos position) {
        int open = countOpenAbove(world, position);
        return open >= OPEN_ABOVE_NEEDED;
    }

    private int countOpenAbove(World world, BlockPos position) {
        int open = 0;
        for (int i = 1; i <= 64; i++) {
            BlockState state = world.getBlockState(position.up(i));
            if (!state.isAir() && !state.isReplaceable()) {
                break;
            }
            open = i;
        }
        return open;
    }

    /**
     * Sucht die beste Position innerhalb des Radius: begehbar (Fuesse/Kopf
     * frei, fester Boden darunter) mit Himmelueberblick. Praeferiert nahe
     * und auf gleicher Hoehe.
     */
    private Vec3d findEscapePosition(MinecraftClient client) {
        World world = client.world;
        BlockPos origin = client.player.getBlockPos();
        int maxRadius = radius.intValue();
        int radiusSquared = maxRadius * maxRadius;
        int minY = origin.getY() - 4;
        int maxY = origin.getY() + Math.min(maxRadius, 48);

        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int dx = -maxRadius; dx <= maxRadius; dx++) {
            for (int dz = -maxRadius; dz <= maxRadius; dz++) {
                int horizontalSquared = dx * dx + dz * dz;
                if (horizontalSquared > radiusSquared) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    BlockPos candidate = origin.add(dx, y - origin.getY(), dz);
                    if (!isStandable(world, candidate)) {
                        continue;
                    }
                    if (countOpenAbove(world, candidate) < OPEN_ABOVE_NEEDED) {
                        continue;
                    }
                    double score = horizontalSquared * 4.0 + Math.abs(y - origin.getY()) * 10.0;
                    if (score < bestScore) {
                        bestScore = score;
                        best = candidate;
                    }
                }
            }
        }
        return best == null ? null : Vec3d.ofCenter(best);
    }

    private boolean isStandable(World world, BlockPos pos) {
        BlockState feet = world.getBlockState(pos);
        BlockState head = world.getBlockState(pos.up());
        BlockState ground = world.getBlockState(pos.down());
        return (feet.isAir() || feet.isReplaceable())
                && (head.isAir() || head.isReplaceable())
                && ground.isSolid();
    }
}