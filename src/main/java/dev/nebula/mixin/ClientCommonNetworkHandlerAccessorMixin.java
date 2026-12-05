package dev.nebula.mixin;

import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor fuer die {@code connection}-Referenz von
 * {@code ClientCommonNetworkHandler} (fuer den Ersatzpaket-Versand bei
 * NoFall/Packet-Events).
 *
 * <p>Bewusst als Interface-Accessor statt {@code @Shadow}-Feld: nur
 * Annotation-Stringwerte (z. B. {@code "connection"}) werden beim
 * Remappping zur intermediaries-Umgebung sauber umbenannt, damit die
 * Referenz im remappten Jar korrekt am Zielfeld angeschlossen bleibt.</p>
 */
@Mixin(ClientCommonNetworkHandler.class)
public interface ClientCommonNetworkHandlerAccessorMixin {
    @Accessor("connection")
    ClientConnection nebula$getConnection();
}