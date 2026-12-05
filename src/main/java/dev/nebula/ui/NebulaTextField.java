package dev.nebula.ui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Text entry with a tooltip that follows the screen's independent UI scale. */
final class NebulaTextField extends TextFieldWidget {
    private Tooltip nebulaTooltip;

    NebulaTextField(TextRenderer font, int x, int y, int width, int height, Text label) {
        super(font, x, y, width, height, label);
    }

    @Override
    public void setTooltip(Tooltip tooltip) {
        nebulaTooltip = tooltip;
    }

    Tooltip nebulaTooltip() {
        return nebulaTooltip;
    }

    @Override
    public boolean charTyped(CharInput input) {
        // Some Linux backends also emit printable characters for Ctrl shortcuts.
        // Keep Ctrl+F/A/C/V out of the text while preserving AltGr characters.
        if ((input.modifiers() & GLFW.GLFW_MOD_CONTROL) != 0
                && (input.modifiers() & GLFW.GLFW_MOD_ALT) == 0) return true;
        return super.charTyped(input);
    }

    @Override
    public void appendClickableNarrations(NarrationMessageBuilder builder) {
        super.appendClickableNarrations(builder);
        if (nebulaTooltip != null) nebulaTooltip.appendNarrations(builder);
    }
}
