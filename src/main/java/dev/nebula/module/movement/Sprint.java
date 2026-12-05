package dev.nebula.module.movement;

import dev.nebula.core.event.EventListener;
import dev.nebula.core.event.events.MoveEvent;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Sprintet automatisch, solange sich der Spieler bewegt.
 *
 * <p>{@code OmniSprint} aktiviert den Sprint zusaetzlich fuer seitliche/
 * rueckwaertige Bewegung.</p>
 */
public class Sprint extends Module {
    private final BooleanSetting omniSprint = reg(new BooleanSetting("OmniSprint",
            "Sprintet auch bei seitlicher/rueckwaertiger Bewegung", false));

    public Sprint() {
        super("Sprint", "Automatischer Sprint waehrend der Bewegung", Category.MOVEMENT);
    }

    @EventListener
    public void nebula$onMove(MoveEvent event) {
        if (event.client.player == null) {
            return;
        }
        ClientPlayerEntity player = event.client.player;
        if (player.isSneaking() || player.isUsingItem() || player.getAbilities().flying) {
            return;
        }
        boolean forward = event.input.forward();
        boolean backward = event.input.backward();
        boolean left = event.input.left();
        boolean right = event.input.right();
        boolean moving = forward || backward || left || right;
        boolean shouldSprint = event.input.sprint()
                || (moving && forward)
                || (omniSprint.booleanValue() && moving);
        if (shouldSprint && !player.isSprinting()) {
            player.setSprinting(true);
        }
    }
}