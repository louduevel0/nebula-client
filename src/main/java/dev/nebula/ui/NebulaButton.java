package dev.nebula.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** A native, keyboard-accessible button with Nebula's visual treatment. */
public class NebulaButton extends ClickableWidget {
    static final int TEXT = 0xFFE5ECF7;
    static final int MUTED = 0xFF92A1BB;
    static final int ACCENT = 0xFF78DCCB;
    static final int BORDER = 0xFF2C374D;
    private final Supplier<Text> label;
    private final BooleanSupplier selected;
    private final boolean leftAligned;
    private final Runnable action;
    private long lastFrame = System.nanoTime();
    private long pressedAt;
    private float hoverAmount;
    private float selectedAmount;
    private boolean switchStyle;
    private Tooltip nebulaTooltip;

    public NebulaButton(int x, int y, int width, int height, Supplier<Text> label,
                        BooleanSupplier selected, boolean leftAligned, Runnable action) {
        super(x, y, width, height, label.get());
        this.label = label;
        this.selected = selected;
        this.leftAligned = leftAligned;
        this.action = action;
        this.selectedAmount = selected.getAsBoolean() ? 1 : 0;
    }

    public NebulaButton asToggle() {
        switchStyle = true;
        return this;
    }

    @Override
    public void setTooltip(Tooltip tooltip) {
        // The screen renders tooltips in the same enlarged coordinate system.
        nebulaTooltip = tooltip;
    }

    Tooltip nebulaTooltip() {
        return nebulaTooltip;
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        pressedAt = System.nanoTime();
        action.run();
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (active && visible && isFocused() && input.isEnterOrSpace()) {
            playDownSound(MinecraftClient.getInstance().getSoundManager());
            pressedAt = System.nanoTime();
            action.run();
            return true;
        }
        return false;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
        if (nebulaTooltip != null) nebulaTooltip.appendNarrations(builder);
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        setMessage(label.get());
        var font = MinecraftClient.getInstance().textRenderer;
        boolean on = selected.getAsBoolean();
        long now = System.nanoTime();
        double seconds = Math.min(.1, (now - lastFrame) / 1_000_000_000.0);
        lastFrame = now;
        hoverAmount = UiMotion.approach(hoverAmount, isHovered() && active ? 1 : 0, seconds);
        selectedAmount = UiMotion.approach(selectedAmount, on ? 1 : 0, seconds);
        int fill = UiMotion.blend(0xFF1B2537, 0xFF293B50, hoverAmount);
        fill = UiMotion.blend(fill, 0xFF223D40, selectedAmount);
        float press = 1 - UiMotion.progress(pressedAt, 180);
        fill = UiMotion.blend(fill, 0xFF42666A, press * .5f);
        context.fill(getX(), getY(), getRight(), getBottom(), active ? fill : 0xFF151D2B);
        if (on && !switchStyle) context.fill(getX(), getY(), getX() + 2, getBottom(), ACCENT);
        context.drawStrokedRectangle(getX(), getY(), width, height,
                isFocused() ? ACCENT : on ? 0xFF42655F : BORDER);
        boolean smallSwitch = switchStyle && width < 60;
        int textRoom = switchStyle && !smallSwitch ? width - 46 : width - 12;
        String text = font.trimToWidth(getMessage().getString(), Math.max(0, textRoom));
        int tx = leftAligned ? getX() + 8 : getX() + (width - font.getWidth(text)) / 2;
        if (switchStyle && !smallSwitch) tx = getX() + 8;
        int textY = smallSwitch ? getY() + 6 : getY() + (height - 8) / 2;
        context.drawText(font, text, tx, textY,
                !active ? 0xFF536078 : on ? ACCENT : TEXT, false);
        if (switchStyle) {
            int trackX = smallSwitch ? getX() + (width - 22) / 2 : getRight() - 31;
            int trackY = smallSwitch ? getBottom() - 15 : getY() + (height - 10) / 2;
            context.fill(trackX, trackY, trackX + 22, trackY + 10,
                    UiMotion.blend(0xFF364258, 0xFF397E76, selectedAmount));
            int thumbX = trackX + 2 + Math.round(12 * selectedAmount);
            context.fill(thumbX, trackY + 2, thumbX + 6, trackY + 8,
                    UiMotion.blend(MUTED, ACCENT, selectedAmount));
        }
    }
}
