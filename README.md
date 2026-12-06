# Nebula Client

Minecraft-Client für **Minecraft 1.21.11 (Fabric)** mit einer nativen,
vergrößerbaren Oberfläche für Module, Einstellungen und Tastenbelegungen.
Chat-Commands (``/nebula`` und ``.``-Präfix) stehen zusätzlich zur Verfügung.

## Versionen (verifiziert, nicht geraten)

| Komponente       | Version                          |
|------------------|----------------------------------|
| Minecraft        | 1.21.11                          |
| Yarn-Mappings    | 1.21.11+build.6                  |
| Fabric Loader    | >= 0.20.1                        |
| Fabric API       | 0.141.7+1.21.11                  |
| Fabric Loom      | 1.19.2                           |
| Java (Compile)   | 21 (``options.release = 21``)    |

## Bauen

```bash
./gradlew build
```

Das gebaute Mod-Jar liegt unter ``build/libs/nebula-client-1.0.0.jar``.

**Hinweis zur Toolchain:** Fabric Loom 1.19.2 erwartet für den Gradle-Daemon
mindestens JVM 25; kompiliert wird dennoch mit Java-21-Ziel
(``options.release = 21``). Ein aktuelles System-JDK (>= 25) zum Bauen genügt —
kein separates JDK 21 nötig.

## Installation

1. Minecraft 1.21.11 mit Fabric Loader (>= 0.20.1) installieren.
2. [Fabric API](https://modrinth.com/mod/fabric-api) (1.21.11) in den ``mods``-Ordner legen.
3. ``nebula-client-1.0.0.jar`` ebenfalls in den ``mods``-Ordner legen.

## Oberfläche und Bedienablauf

**Im Spiel öffnen:** **Rechts-Shift** oder **Rechts-Strg** drücken – in einer
Einzelspielerwelt genauso wie auf einem Server. Alternativ im Pausenmenü
**Nebula** wählen, `/nebula ui` oder `.ui` eingeben. Beide Öffnen-Tasten können
unter Minecraft → Optionen → Steuerung → Tastenbelegung → Misc geändert werden.
Auch das Hauptmenü enthält einen Nebula-Button.

Die ClickGUI zeigt ein **Fenster je Kategorie**. Alle 18 Module passen bei
normaler Fenstergröße in die Übersicht; aktive Module sind farbig markiert.

- **Linksklick auf ein Modul:** direkt ein-/ausschalten.
- **Rechtsklick oder `>`:** Einstellungen und Tastenbelegung des Moduls öffnen.
- **Fenstertitel ziehen:** Kategorie verschieben; Rechtsklick auf den Titel oder
  **− / +** am Fenster klappt die Kategorie ein bzw. aus.
- **Suche / Strg+F:** nach Modulname, Beschreibung oder Kategorie filtern.
  „Nur aktive“ reduziert die Liste auf eingeschaltete Module.
- **Mausrad über einer Kategorie:** durch die Module dieses Fensters scrollen.
- **Layout:** Fenster wieder übersichtlich anordnen und aufklappen.
- **Esc:** aus Einstellungen zur Übersicht, danach zurück ins Spiel.
  Rechts-Shift/-Strg schließen die Übersicht ebenfalls.

Die Welt bleibt sichtbar und läuft weiter; das Menü pausiert auch im
Einzelspieler nicht. Geöffnete Chats/Inventare fangen die Öffnen-Taste ab,
um beim Tippen oder Bedienen anderer Screens kein Menü darüberzulegen.

Die Übersicht startet mit **125 %** zusätzlichem Zoom. **− / +** in der
Kopfleiste passen ihre Größe an; die Einstellungsansicht verwendet denselben Maßstab. **FX** schaltet die sanften Hover- und
Schalteranimationen um. Das Hintergrundmotiv der alten Vollbildübersicht
entfällt zugunsten einer freien Sicht auf die Welt. Fensterpositionen,
eingeklappte Kategorien, Maßstäbe und FX werden gespeichert.

Einstellungen: Booleans über Schalter, Modi über Auswahl-Buttons, Zahlen mit
**Enter / OK** übernehmen. Ungültige Eingaben bleiben zur Korrektur stehen.
Tastenbelegung anklicken und eine Taste/Maustaste drücken; **Entf/Backspace**
löst die Belegung, **Esc** bricht ab. Beide Menütasten werden bei Konflikten
erkannt. **Standards** setzt nach Rückfrage nur die Modul-Einstellungen zurück.
Alle übernommenen Änderungen werden automatisch gespeichert.

Details und Prüfschritte: [UI-/UX-Flow](docs/UI.md).

## Commands

### Slash-Commands (``/nebula``)

| Command                                | Wirkung                                      |
|----------------------------------------|----------------------------------------------|
| ``/nebula`` / ``/nebula list``         | Modul-Liste (nach Kategorien, aktive grün)   |
| ``/nebula ui`` / ``.ui``              | Grafischen Modul-Browser öffnen              |
| ``/nebula toggle <modul>``             | Modul ein-/ausschalten                       |
| ``/nebula info <modul>``               | Settings eines Moduls anzeigen               |
| ``/nebula set <modul> <setting> <wert>`` | Setting ändern (wird sofort gespeichert)   |
| ``/nebula bind <modul> <taste>``       | Keybind setzen (z. B. ``g``, ``f``, ``mouse.left``) |
| ``/nebula save``                       | Config speichern                             |
| ``/nebula help``                       | Hilfe                                        |

Modulnamen dürfen eindeutig abgekürzt werden (``/nebula toggle kill`` reicht).

### Chat-Kommandos (``.``-Präfix)

Entsprechen 1:1 den Slash-Commands: ``.list``, ``.toggle``, ``.info``,
``.set``, ``.bind``, ``.save``, ``.help`` — z. B. ``.toggle killaura`` oder
``.set flight speed 0.3``.

Alle Antworten werden **gebündelt** (eine Chat-Nachricht pro Kommando, kein
Chat-Flood). Keybinds erscheinen in den vanilla-Steuereinstellungen unter
Kategorie „Misc" (Standard: ungebunden).

## Module

| Kategorie | Module | Kern-Settings |
|-----------|--------|----------------|
| Combat    | **KillAura** | Range, CPS, Mode (SINGLE/MULTIPLE), Priority (DISTANCE/HEALTH), SilentRotation |
| Combat    | **AutoClicker** | CPS, OnlyWhileAttacking |
| Combat    | **Velocity** | Mode (FULL/PARTIAL) |
| Movement  | **Sprint** | OmniSprint |
| Movement  | **Speed** | Multiplier, Mode (GROUND/AIR/BOTH) |
| Movement  | **Flight** | Speed, Hover |
| Movement  | **NoFall** | Mode (PACKET/CLIENT) |
| Movement  | **Step** | StepHeight |
| Player    | **FastPlace** | ResetCooldown |
| Player    | **NoRotate** | Mode (FULL/HEAD/SMOOTH), SmoothSpeed |
| Render    | **ESP** (EntityHighlight) | Mode (GLOW/LINES), Range, Targets, MaxEntities, Color |
| Render    | **FullBright** | Gamma, RemoveDarkness, NightVision |
| Render    | **NoWeather** | ClearRain, ClearThunder |
| Render    | **NoFog** | Mode (FULL/WATER) |
| Misc      | **AutoRespawn** | Delay |
| Misc      | **AntiBlind** | RemoveEffect, CancelDamageTilt |
| Misc      | **Freecam** | Speed, RestoreState |
| Misc      | **PearlEscape** | Radius, OnlyWhenEnclosed, ResetFall, Speed |

## Config

Gespeichert wird als JSON (Gson) unter ``config/nebula/config.json`` —
automatisch bei ``/nebula save``, ``.set``, Disconnect und Client-Beenden.
Toggle-States, alle Settings, Modul-Tastenbelegungen, UI-Maßstäbe, Fensterpositionen und FX werden
gespeichert; beim Start wird die Config geladen (Settings zuerst, dann Toggle-State).
Die UI speichert jede übernommene Änderung. Dateien werden zunächst temporär
geschrieben und anschließend ersetzt. Ältere Configs ohne UI- oder Keybind-Felder
bleiben lesbar. Tastenbelegungen aus UI/Commands werden zusätzlich mit den
Minecraft-Optionen synchronisiert.

## Architektur

```
src/main/java/
├── dev/nebula/
│   ├── NebulaClient.java          # Einstiegspunkt (ClientModInitializer), verdrahtet alle Systeme
│   ├── core/
│   │   ├── NebulaCore.java        # Zentraler Holder (EventBus, Module, Config, Commands)
│   │   ├── event/                 # EventBus, @EventListener, Event/Cancellable-Basistypen
│   │   │   └── events/            # TickEvent.Client/End, MoveEvent, AttackEvent,
│   │   │                          # DamageEvent, C2SPacketEvent, S2CPacketEvent, WorldRenderEvent
│   │   └── config/                # ConfigManager + ClientConfig/ModuleConfig (Gson)
│   ├── setting/                   # Setting-Basis + Boolean/Double/Int/Enum/ModeString
│   │                              # (typed, clamped, Change-Callbacks, String-Parsing)
│   ├── module/                    # Module (abstrakt, Toggle + Settings + TickHook),
│   │   ├── combat/ …              # Category (COMBAT/MOVEMENT/PLAYER/RENDER/MISC),
│   │   └── ...                    # ModuleManager (Registrierung, Prefix-Suche, Keybinds)
│   ├── command/                   # ClientCommandManager (/nebula + Chat-Präfix),
│   │                              # ChatOutput (gebuendelte Antworten)
│   ├── ui/                        # Nativer Modul-Browser, Menüzugänge, skalierte Widgets,
│   │                              # Voxel-Hintergrund und zeitbasierte Animationen
│   ├── util/                      # Timer, McUtils, RotationManager (FULL/HEAD/SMOOTH),
│   │                              # RenderHelper (ESP-Linien)
│   └── mixin/                     # 9 Mixins (siehe unten)
└── net/minecraft/client/render/
    └── NebulaRenderLayers.java    # Helper im MC-Paket: package-private RenderLayer.of(...)
```

### Event-Bus

Synchroner Reflection-Bus (nur Client-Thread). Events werden von Fabric-Events
(``ClientTickEvents``, ``WorldRenderEvents.AFTER_ENTITIES``) und Mixins dispatcht.
Aktive Module registrieren sich beim Enable auf dem Bus, beim Disable wieder ab.

### Mixins (``nebula.mixins.json``)

| Mixin | Ziel | Zweck |
|-------|------|-------|
| ClientPlayerEntityMixin | ClientPlayerEntity.tick (HEAD) | MoveEvent dispatchen + FastPlace-Cooldown-Reset |
| MinecraftClientAccessorMixin | MinecraftClient | @Accessor auf privates ``itemUseCooldown`` |
| PlayerEntityMixin | PlayerEntity.attack (HEAD, cancellable) | AttackEvent |
| ClientPlayNetworkHandlerMixin | sendChatMessage / onEntityDamage | Chat-Kommando-Interception / DamageEvent |
| ClientCommonNetworkHandlerMixin | sendPacket (HEAD, cancellable) | C2SPacketEvent + Ersatzpaket-Versand |
| ClientCommonNetworkHandlerAccessorMixin | ClientCommonNetworkHandler | @Accessor auf ``connection`` |
| ClientConnectionMixin | channelRead0 (HEAD, cancellable) | S2CPacketEvent |
| FogRendererMixin | FogRenderer | @Accessor auf ``fogEnabled`` / ``FOG_MODIFIERS`` |
| GameOptionsMixin | GameOptions | @Accessor auf ``gamma`` |

**Wichtig (Loom-Remapping):** Alle Mixin-Ziel-Referenzen laufen über
Annotation-Stringwerte bzw. Bytecode-Referenzen, die Loom beim Remappping
zuverlässig auf intermediary umbenannt (verifiziert am gebauten Jar:
``field_1752``, ``field_45589``, ``field_1840``, ``method_5773`` …).
Deshalb werden private Zielfelder konsequent über **Interface-Accessor-Mixins**
(``@Accessor("…")``) angesprochen und nicht über ``@Shadow``-Feld-Deklarationen —
letztere bleiben im Remap-Jar unter dem yarn-Namen stehen und wären in der
Produktion (intermediary-Runtime) nicht mehr angeschlossen worden.

## Caveats

- **Flight:** Einfaches Ability-Manipulation (``allowFlying``/``flying``). Auf
  Servern **mit** Anti-Flug-Prüfung führt das zu Rubber-Banding/Kicks — das
  Modul ist bewusst nur für server-seitig kreative-/flug-erlaubte Kontexte
  gedacht und so dokumentiert.
- **ESP im LINES-Modus:** experimentsell. Die Welt-Linien werden camera-relativ
  über ``RenderPipelines.LINES`` gezeichnet; die Koordinaten-Semantik ist ohne
  Live-Test nicht validiert. Der Standard-Modus **GLOW** (vanilla
  Glow-Effekt) ist die verlässliche Variante.
- **Velocity:** Wirkt nur client-seitig (Paket-Verschlucken bzw. Velocity-
  Dämpfung). Server, die die Position hart validieren, bemerken den Knockback
  weiterhin.
- **NoFall im CLIENT-Modus:** rein kosmetisch (``fallDistance`` zurücksetzen);
  nur der Standard-PACKET-Modus korrigiert das ``onGround``-Flag ausgehender
  Bewegungs-Pakete.
- **Speed/Step:** einfache,Velocity-Skalierung bzw. Stall-Erkennung; auf
  Anti-Speed-Servern mögliches Rubber-Banding.
- **FastPlace:** setzt ``itemUseCooldown`` (in 1.21.11 ein Feld von
  ``MinecraftClient``, nicht von ``ClientPlayerEntity``) pro Tick zurück.
- **PearlEscape:** Nach dem Perlen-Wurf wird auf das Verschwinden der
  Perle gewartet (bis 10 s, plus 300 ms für Teleport-Pakete), dann bei
  fehlendem Himmelueberblick (Dach aus festen Blöcken über < 4 freien
  Blöcken) die nächste behbare Position mit Himmelueberblick im Radius
  gesucht und dorthin "ngeflogen" (temporaere Flug-Abilities, velocity-
  basiert — wie Flight). Auf Servern mit strenger Movement-/Anti-Fly-
  Pruefung moegliches Rubber-Banding; der Finale-Snap liegt unter 1.2
  Blöcken und ist bewegungstolerant.

## Prüfbefehle

```bash
./gradlew build          # Kompilieren + Jar bauen (erwartet: BUILD SUCCESSFUL)
```

Getestet wurde der Build sowie die korrekte intermediary-Remappung der Mixins
im gebauten Jar (per ``javap``/``strings`` gegen die verifizierten
Mapping-Einträge).

## Lizenz

MIT — siehe [LICENSE](LICENSE).
