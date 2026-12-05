package dev.nebula.mixin;

import dev.nebula.command.ClientCommandManager;
import dev.nebula.core.NebulaCore;
import dev.nebula.core.event.events.DamageEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks in {@code ClientPlayNetworkHandler}:
 * <ul>
 *   <li>{@code sendChatMessage}: abfangen von Chat-Kommandos mit {@code .}-Praefix,</li>
 *   <li>{@code onEntityDamage}: feuert das {@link DamageEvent}, wenn der lokale
 *       Spieler getroffen wird (Basis fuer Velocity/AntiBlind).</li>
 * </ul>
 */
@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void nebula$onSendChatMessage(String message, CallbackInfo ci) {
        NebulaCore core = NebulaCore.get();
        if (core == null) {
            return;
        }
        ClientCommandManager commandManager = core.commandManager();
        if (commandManager.handleChatMessage(message)) {
            ci.cancel();
        }
    }

    @Inject(method = "onEntityDamage", at = @At("TAIL"))
    private void nebula$onEntityDamage(EntityDamageS2CPacket packet, CallbackInfo ci) {
        NebulaCore core = NebulaCore.get();
        if (core == null) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null) {
            return;
        }
        if (packet.entityId() != client.player.getId()) {
            return;
        }
        core.eventBus().fire(new DamageEvent(client.player, packet.sourceType(), packet.sourcePosition().orElse(null)));
    }
}