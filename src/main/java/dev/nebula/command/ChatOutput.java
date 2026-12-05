package dev.nebula.command;

import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Gebuendelte Chat-Ausgabe. Alle Antworten eines Kommandos werden zu einer
 * einzelnen Nachricht zusammengefasst (kein Chat-Flood).
 */
public final class ChatOutput {
    public static final Text PREFIX = Text.literal("§8[§bNebula§8] §7");

    private ChatOutput() {
    }

    /**
     * Sendet mehrere Zeilen als EINE Chat-Nachrase (zeilenumgebrochen).
     */
    public static void send(MinecraftClient client, List<Text> lines) {
        if (lines == null || lines.isEmpty() || client == null) {
            return;
        }
        Text joined = join(lines);
        if (client.player != null) {
            client.player.sendMessage(joined, false);
        } else if (client.inGameHud != null && client.inGameHud.getChatHud() != null) {
            client.inGameHud.getChatHud().addMessage(joined);
        }
    }

    public static void sendLine(MinecraftClient client, Text line) {
        send(client, List.of(line));
    }

    public static void sendLines(List<Text> lines) {
        send(MinecraftClient.getInstance(), lines);
    }

    public static net.minecraft.text.MutableText join(java.util.List<Text> lines) {
        net.minecraft.text.MutableText result = Text.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                result = result.append(Text.literal("\n"));
            }
            result = result.append(lines.get(i));
        }
        return result;
    }

    public static Text prefix() {
        return PREFIX;
    }

    public static Text info(String message) {
        return Text.literal(message).formatted(Formatting.GRAY);
    }

    public static Text success(String message) {
        return Text.literal(message).formatted(Formatting.GREEN);
    }

    public static Text error(String message) {
        return Text.literal(message).formatted(Formatting.RED);
    }

    /**
     * "Modul ein-/ausgeschaltet"-Meldung.
     */
    public static Text moduleToggledText(Module module) {
        return Text.literal(module.getName())
                .formatted(Formatting.YELLOW)
                .append(Text.literal(module.isEnabled() ? " enabled" : " disabled")
                        .formatted(module.isEnabled() ? Formatting.GREEN : Formatting.RED));
    }

    /**
     * Komplette Modul-Liste, nach Kategorien gebuendelt (eine Zeile pro
     * Kategorie + Header + Hinweis). Aktive Module gruen, inaktive dunkelgrau.
     */
    public static List<Text> moduleListLines(ModuleManager moduleManager) {
        List<Text> lines = new ArrayList<>();
        List<Module> modules = moduleManager.getModules();
        long enabledCount = modules.stream().filter(Module::isEnabled).count();
        lines.add(Text.literal("Nebula Modules ")
                .formatted(Formatting.GOLD)
                .append(Text.literal("(" + enabledCount + "/" + modules.size() + " active)")
                        .formatted(Formatting.DARK_GRAY)));
        for (Category category : Category.values()) {
            List<Module> inCategory = modules.stream()
                    .filter(module -> module.getCategory() == category)
                    .toList();
            if (inCategory.isEmpty()) {
                continue;
            }
            net.minecraft.text.MutableText line = Text.literal(category.getDisplayName() + ": ").formatted(Formatting.DARK_GRAY);
            for (int i = 0; i < inCategory.size(); i++) {
                Module module = inCategory.get(i);
                if (i > 0) {
                    line = line.append(Text.literal(", ").formatted(Formatting.DARK_GRAY));
                }
                line = line.append(Text.literal(module.getName())
                        .formatted(module.isEnabled() ? Formatting.GREEN : Formatting.DARK_GRAY));
            }
            lines.add(line);
        }
        lines.add(info("Use /nebula help for commands"));
        lines.add(info("Open module browser: /nebula ui or Right Shift"));
        return lines;
    }

    /**
     * Liste aller Settings eines Moduls mit aktuellen Werten.
     */
    public static List<Text> moduleSettingLines(Module module) {
        List<Text> lines = new ArrayList<>();
        lines.add(Text.literal(module.getName() + " Settings:")
                .formatted(Formatting.GOLD)
                .append(Text.literal(" - " + module.getDescription()).formatted(Formatting.DARK_GRAY)));
        for (var setting : module.getSettings()) {
            lines.add(info("  " + setting.getName() + " = " + setting.getValue()
                    + " §8(" + setting.getTypeName() + ")"));
        }
        return lines;
    }

    public static List<Text> helpLines() {
        List<Text> lines = new ArrayList<>();
        lines.add(Text.literal("Nebula Commands:").formatted(Formatting.GOLD));
        lines.add(info("  /nebula ui | .ui       - Modul-Browser oeffnen (auch Right Shift)"));
        lines.add(info("  /nebula | .            - Module list"));
        lines.add(info("  /nebula toggle <mod> | .toggle <mod>"));
        lines.add(info("  /nebula set <mod> <setting> <value> | .set <mod> <setting> <value>"));
        lines.add(info("  /nebula info <mod>     - Settings eines Moduls anzeigen"));
        lines.add(info("  /nebula bind <mod> <key> | .bind <mod> <key>"));
        lines.add(info("  /nebula save           - Config speichern"));
        lines.add(info("  Chat-Kommandos mit .-Praefix funktionieren ebenso."));
        return lines;
    }
}
