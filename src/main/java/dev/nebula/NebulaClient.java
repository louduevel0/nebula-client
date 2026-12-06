package dev.nebula;

import dev.nebula.core.NebulaCore;
import dev.nebula.core.event.events.TickEvent;
import dev.nebula.core.event.events.WorldRenderEvent;
import dev.nebula.module.ModuleManager;
import dev.nebula.module.combat.AutoClicker;
import dev.nebula.module.combat.KillAura;
import dev.nebula.module.combat.Velocity;
import dev.nebula.module.misc.AntiBlind;
import dev.nebula.module.misc.AutoRespawn;
import dev.nebula.module.misc.Freecam;
import dev.nebula.module.misc.PearlEscape;
import dev.nebula.module.movement.Flight;
import dev.nebula.module.movement.NoFall;
import dev.nebula.module.movement.Sprint;
import dev.nebula.module.movement.Speed;
import dev.nebula.module.movement.Step;
import dev.nebula.module.player.FastPlace;
import dev.nebula.module.player.NoRotate;
import dev.nebula.module.render.EntityHighlight;
import dev.nebula.module.render.FullBright;
import dev.nebula.module.render.NoFog;
import dev.nebula.module.render.NoWeather;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Einstiegspunkt des Nebula-Clients (nur Client-Umgebung).
 *
 * <p>Verdrahtet alle Kern-Systeme: Event-Bus, Module, Settings, Config,
 * Commands und Keybinds. Interaction erfolgt ausschliesslich ueber Commands
 * ({@code /nebula} bzw. Chat mit {@code .}-Praefix) und Chat-Ausgabe - es gibt
 * bewusst keine eigene UI (kein Screen, kein HUD, kein Overlay).</p>
 */
public class NebulaClient implements ClientModInitializer {
    public static final String MOD_ID = "nebula";
    public static final String DISPLAY_NAME = "Nebula Client";
    public static final Logger LOGGER = LoggerFactory.getLogger("nebula");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initialisiere {}...", DISPLAY_NAME);
        NebulaCore core = new NebulaCore();

        registerModules(core.moduleManager());
        core.moduleManager().registerKeyBinds();
        // ModuleManager lauscht auf TickEvent.Client fuer Keybind-Toggles.
        core.eventBus().register(core.moduleManager());

        // Config laden (Module + Settings aus config/nebula/config.json).
        core.configManager().load(core.moduleManager());

        // /nebula als Vanilla-Command registrieren.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                core.commandManager().registerDispatcher(dispatcher));

        // Eigene Tick-Events von Fabric-Events dispatchen.
        ClientTickEvents.START_CLIENT_TICK.register(client ->
                core.eventBus().fire(new TickEvent.Client(client)));
        ClientTickEvents.END_CLIENT_TICK.register(client ->
                core.eventBus().fire(new TickEvent.End(client)));

        // World-Render-Event (fuer ESP-Linien) von Fabric dispatchen.
        WorldRenderEvents.AFTER_ENTITIES.register(context ->
                core.eventBus().fire(new WorldRenderEvent(context)));

        // Config bei Disconnect und Client-Beenden speichern.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                core.configManager().save(core.moduleManager()));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client ->
                core.configManager().save(core.moduleManager()));

        LOGGER.info("{} bereit: {} Module, /nebula bzw. Chat-Kommandos mit .-Praefix",
                DISPLAY_NAME, core.moduleManager().getModules().size());
    }

    private void registerModules(ModuleManager moduleManager) {
        // Combat
        moduleManager.register(new KillAura());
        moduleManager.register(new AutoClicker());
        moduleManager.register(new Velocity());
        // Movement
        moduleManager.register(new Sprint());
        moduleManager.register(new Speed());
        moduleManager.register(new Flight());
        moduleManager.register(new NoFall());
        moduleManager.register(new Step());
        // Player
        moduleManager.register(new FastPlace());
        moduleManager.register(new NoRotate());
        // Render
        moduleManager.register(new EntityHighlight());
        moduleManager.register(new FullBright());
        moduleManager.register(new NoWeather());
        moduleManager.register(new NoFog());
        // Misc
        moduleManager.register(new AutoRespawn());
        moduleManager.register(new AntiBlind());
        moduleManager.register(new Freecam());
        moduleManager.register(new PearlEscape());
    }
}