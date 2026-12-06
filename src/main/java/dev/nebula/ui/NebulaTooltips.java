package dev.nebula.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.tooltip.Tooltip;

import java.util.List;

/** Tooltips rendered inside the same coordinate system as their widgets. */
final class NebulaTooltips {
    private Element previous;
    private long since;

    void render(List<? extends Element> children, DrawContext context, int mx, int my, int width, int height, boolean blocked) {
        Tooltip tooltip = null;
        Element target = null;
        for (int i = children.size() - 1; i >= 0; i--) {
            Element child = children.get(i);
            if (!child.isMouseOver(mx, my)) continue;
            if (child instanceof NebulaButton button) tooltip = button.nebulaTooltip();
            if (child instanceof NebulaTextField field) tooltip = field.nebulaTooltip();
            if (tooltip != null) { target = child; break; }
        }
        if (previous != target) { previous = target; since = System.nanoTime(); }
        if (tooltip == null || blocked || System.nanoTime() - since < 650_000_000L) return;
        var client = MinecraftClient.getInstance();
        var font = client.textRenderer;
        var lines = tooltip.getLines(client);
        int tw = lines.stream().mapToInt(font::getWidth).max().orElse(0) + 12;
        int th = lines.size() * 11 + 10;
        int x = Math.clamp(mx + 10, 4, Math.max(4, width - tw - 4));
        int y = my + 14;
        if (y + th > height - 4) y = Math.max(4, my - th - 8);
        context.createNewRootLayer();
        context.fill(x, y, x + tw, y + th, 0xFA111E2E);
        context.drawStrokedRectangle(x, y, tw, th, 0xFF568A83);
        for (int i = 0; i < lines.size(); i++) context.drawText(font, lines.get(i), x + 6, y + 5 + i * 11, NebulaButton.TEXT, false);
    }
}
