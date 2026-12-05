package dev.nebula.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.nebula.core.NebulaCore;
import dev.nebula.module.Module;
import dev.nebula.setting.Setting;
import dev.nebula.ui.NebulaUi;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Command-System des Clients.
 *
 * <p>Registriert den Vanilla-Brigadier-Command {@code /nebula} (ueber
 * Fabric's {@code ClientCommandRegistrationCallback}) und interpretet zusaetzlich
 * Chat-Nachrichten mit {@code .}-Praefix (gebuetelt via {@code .toggle},
 * {@code .set}, {@code .bind}, {@code .list}, {@code .save}, {@code .help}).</p>
 *
 * <p>Antworten gehen gebuendelt in den Chat; {@code /nebula ui} oeffnet den Modul-Browser.</p>
 */
public class ClientCommandManager {
    public static final String COMMAND_NAME = "nebula";
    public static final char CHAT_PREFIX = '.';

    private final NebulaCore core;

    public ClientCommandManager(NebulaCore core) {
        this.core = core;
    }

    /**
     * Registriert {@code /nebula} im Client-Command-Dispatcher.
     */
    public void registerDispatcher(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(literal(COMMAND_NAME)
                .executes(ctx -> reply(ctx, ChatOutput.moduleListLines(core.moduleManager())))
                .then(literal("ui").executes(ctx -> {
                    MinecraftClient client = ctx.getSource().getClient();
                    client.send(() -> NebulaUi.open(client, null));
                    return 1;
                }))
                .then(literal("list")
                        .executes(ctx -> reply(ctx, ChatOutput.moduleListLines(core.moduleManager()))))
                .then(literal("toggle")
                        .then(argument("module", StringArgumentType.word())
                                .executes(ctx -> reply(ctx, toggleLines(
                                        StringArgumentType.getString(ctx, "module"))))))
                .then(literal("set")
                        .then(argument("module", StringArgumentType.word())
                                .executes(ctx -> reply(ctx, ChatOutput.moduleSettingLines(
                                        requireModule(ctx, StringArgumentType.getString(ctx, "module")))))
                                .then(argument("setting", StringArgumentType.word())
                                        .then(argument("value", StringArgumentType.greedyString())
                                                .executes(ctx -> reply(ctx, setLines(
                                                        StringArgumentType.getString(ctx, "module"),
                                                        StringArgumentType.getString(ctx, "setting"),
                                                        StringArgumentType.getString(ctx, "value"))))))))
                .then(literal("info")
                        .then(argument("module", StringArgumentType.word())
                                .executes(ctx -> reply(ctx, ChatOutput.moduleSettingLines(
                                        requireModule(ctx, StringArgumentType.getString(ctx, "module")))))))
                .then(literal("bind")
                        .then(argument("module", StringArgumentType.word())
                                .then(argument("key", StringArgumentType.word())
                                        .executes(ctx -> reply(ctx, bindLines(
                                                StringArgumentType.getString(ctx, "module"),
                                                StringArgumentType.getString(ctx, "key")))))))
                .then(literal("save")
                        .executes(ctx -> {
                            core.configManager().save(core.moduleManager());
                            return reply(ctx, List.of(ChatOutput.success("Config saved to config/"
                                    + dev.nebula.NebulaClient.MOD_ID + "/config.json")));
                        }))
                .then(literal("help")
                        .executes(ctx -> reply(ctx, ChatOutput.helpLines()))));
    }

    /**
     * Verarbeitet Chat-Nachrichten mit {@code .}-Praefix.
     *
     * @return {@code true}, wenn die Nachricht konsumiert wurde (originales
     *         Senden soll abgebrochen werden)
     */
    public boolean handleChatMessage(String message) {
        if (message == null || message.isBlank() || message.charAt(0) != CHAT_PREFIX) {
            return false;
        }
        String[] parts = message.substring(1).trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return false;
        }
        String sub = parts[0].toLowerCase(Locale.ROOT);
        MinecraftClient client = MinecraftClient.getInstance();
        List<Text> lines = new ArrayList<>();
        switch (sub) {
            case "ui" -> {
                client.send(() -> NebulaUi.open(client, null));
                return true;
            }
            case "list", "module", "modules" -> lines.addAll(ChatOutput.moduleListLines(core.moduleManager()));
            case "toggle" -> {
                if (parts.length < 2) {
                    lines.add(ChatOutput.error("Usage: .toggle <module>"));
                } else {
                    lines.addAll(toggleLines(parts[1]));
                }
            }
            case "set" -> {
                if (parts.length < 4) {
                    lines.add(ChatOutput.error("Usage: .set <module> <setting> <value>"));
                } else {
                    String value = String.join(" ", java.util.Arrays.copyOfRange(parts, 3, parts.length));
                    lines.addAll(setLines(parts[1], parts[2], value));
                }
            }
            case "info" -> {
                if (parts.length < 2) {
                    lines.add(ChatOutput.error("Usage: .info <module>"));
                } else {
                    Module module = core.moduleManager().findModule(parts[1]);
                    if (module == null) {
                        lines.add(ChatOutput.error("Unknown module: " + parts[1]));
                    } else {
                        lines.addAll(ChatOutput.moduleSettingLines(module));
                    }
                }
            }
            case "bind" -> {
                if (parts.length < 3) {
                    lines.add(ChatOutput.error("Usage: .bind <module> <key>"));
                } else {
                    lines.addAll(bindLines(parts[1], parts[2]));
                }
            }
            case "save" -> {
                core.configManager().save(core.moduleManager());
                lines.add(ChatOutput.success("Config saved"));
            }
            case "help" -> lines.addAll(ChatOutput.helpLines());
            default -> {
                lines.add(ChatOutput.error("Unknown command: ." + sub));
                lines.addAll(ChatOutput.helpLines());
            }
        }
        ChatOutput.send(client, lines);
        return true;
    }

    // ---------------------------------------------------------------------
    // Aktionen
    // ---------------------------------------------------------------------

    private List<Text> toggleLines(String moduleName) {
        Module module = core.moduleManager().findModule(moduleName);
        if (module == null) {
            return List.of(ChatOutput.error("Unknown module: " + moduleName));
        }
        module.toggle();
        return List.of(ChatOutput.moduleToggledText(module));
    }

    private List<Text> setLines(String moduleName, String settingName, String value) {
        Module module = core.moduleManager().findModule(moduleName);
        if (module == null) {
            return List.of(ChatOutput.error("Unknown module: " + moduleName));
        }
        Setting<?> setting = module.getSetting(settingName);
        if (setting == null) {
            return List.of(ChatOutput.error("Unknown setting '" + settingName + "' for module " + module.getName()),
                    ChatOutput.info("Valid: " + settingNames(module)));
        }
        if (!setting.setValueFromString(value)) {
            return List.of(ChatOutput.error("Invalid value '" + value + "' for " + setting.getName()),
                    ChatOutput.info("Type: " + setting.getTypeName()));
        }
        core.configManager().save(core.moduleManager());
        return List.of(Text.literal("Set ").formatted(Formatting.GRAY)
                .append(Text.literal(module.getName() + "." + setting.getName()).formatted(Formatting.YELLOW))
                .append(Text.literal(" = " + setting.getValue()).formatted(Formatting.GREEN)));
    }

    private List<Text> bindLines(String moduleName, String keyName) {
        Module module = core.moduleManager().findModule(moduleName);
        if (module == null) {
            return List.of(ChatOutput.error("Unknown module: " + moduleName));
        }
        if (module.getKeyBinding() == null) {
            return List.of(ChatOutput.error("Module " + module.getName() + " has no keybind"));
        }
        String normalized = keyName.trim().toLowerCase(Locale.ROOT);
        InputUtil.Key key;
        try {
            key = InputUtil.fromTranslationKey("key." + (normalized.startsWith("mouse.")
                    ? normalized : "keyboard." + normalized));
        } catch (IllegalArgumentException exception) {
            return List.of(ChatOutput.error("Unknown key: " + keyName + " (z. B. 'g', 'f' oder 'mouse.left')"));
        }
        if (key.equals(InputUtil.UNKNOWN_KEY)) {
            return List.of(ChatOutput.error("Unknown key: " + keyName + " (z. B. 'g', 'f' oder 'mouse.left')"));
        }
        module.getKeyBinding().setBoundKey(key);
        net.minecraft.client.option.KeyBinding.updateKeysByCode();
        MinecraftClient.getInstance().options.write();
        core.configManager().save(core.moduleManager());
        return List.of(Text.literal("Bound ").formatted(Formatting.GRAY)
                .append(Text.literal(module.getName()).formatted(Formatting.YELLOW))
                .append(Text.literal(" to ").formatted(Formatting.GRAY))
                .append(Text.literal(key.getLocalizedText().getString()).formatted(Formatting.GREEN)),
                ChatOutput.info("Toggling via key is active; shows in vanilla controls (Misc)."));
    }

    private String settingNames(Module module) {
        List<String> names = new ArrayList<>();
        module.getSettings().forEach(setting -> names.add(setting.getName()));
        return String.join(", ", names);
    }

    private Module requireModule(CommandContext<FabricClientCommandSource> ctx, String moduleName)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Module module = core.moduleManager().findModule(moduleName);
        if (module == null) {
            throw new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(
                    Text.literal("Unknown module: " + moduleName)).create();
        }
        return module;
    }

    private int reply(CommandContext<FabricClientCommandSource> ctx, List<Text> lines) {
        ctx.getSource().sendFeedback(ChatOutput.join(lines));
        return lines.size();
    }
}
