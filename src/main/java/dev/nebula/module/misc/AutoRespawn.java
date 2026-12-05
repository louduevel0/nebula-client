package dev.nebula.module.misc;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.IntegerSetting;
import net.minecraft.client.MinecraftClient;

/**
 * AutoRespawn: loest nach dem Tod (Stereobildschirm sichtbar) automatisch den
 * Respawn aus - ohne eigenen UI-Code, nur ueber {@code showsDeathScreen()} +
 * {@code requestRespawn()}.
 */
public class AutoRespawn extends Module {
    private final IntegerSetting delay = reg(new IntegerSetting("Delay",
            "Verzoegerung vor Respawn in Ticks (20 = 1 Sekunde)", 20, 0, 100));

    private long deathScreenSinceNanos;

    public AutoRespawn() {
        super("AutoRespawn", "Respawned automatisch nach dem Tod", Category.MISC);
    }

    @Override
    protected void onDisable() {
        deathScreenSinceNanos = 0;
    }

    @Override
    protected void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            deathScreenSinceNanos = 0;
            return;
        }
        if (!client.player.showsDeathScreen()) {
            deathScreenSinceNanos = 0;
            return;
        }
        long now = System.nanoTime();
        if (deathScreenSinceNanos == 0) {
            deathScreenSinceNanos = now;
            return;
        }
        long neededNanos = delay.intValue() * 50_000_000L;
        if (now - deathScreenSinceNanos >= neededNanos) {
            deathScreenSinceNanos = 0;
            client.player.requestRespawn();
        }
    }
}