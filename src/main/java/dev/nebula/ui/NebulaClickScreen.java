package dev.nebula.ui;

import dev.nebula.core.NebulaCore;
import dev.nebula.core.config.UiWindowConfig;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.MouseInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static dev.nebula.ui.NebulaButton.*;
import static dev.nebula.ui.NebulaScreen.t;

/** Compact category windows over the world, with direct module toggles. */
public final class NebulaClickScreen extends Screen {
    private static final int HEADER = 22;
    private static final int ROW = 20;
    private final Screen parent;
    private final NebulaCore core;
    private final List<Panel> panels = new ArrayList<>();
    private final NebulaTooltips tooltips = new NebulaTooltips();
    private NebulaTextField search;
    private String query = "";
    private boolean activeOnly;
    private boolean refresh;
    private boolean error;
    private Text status;
    private float scale;
    private int cw, ch, panelWidth, slotHeight, columns;
    private Panel dragging;
    private double dragX, dragY;

    public NebulaClickScreen(Screen parent, NebulaCore core) {
        super(Text.literal("Nebula ClickGUI"));
        this.parent = parent;
        this.core = core;
        for (Category category : Category.values()) panels.add(new Panel(category));
    }

    @Override
    protected void init() {
        scale = (float) Math.max(1, Math.min(core.configManager().getClickGuiScale(),
                Math.min(width / 320.0, height / 240.0)));
        cw = (int) (width / scale);
        ch = (int) (height / scale);
        columns = Math.min(5, Math.max(1, (cw - 12) / 114));
        panelWidth = Math.min(170, (cw - 20 - (columns - 1) * 8) / columns);
        int rows = (Category.values().length + columns - 1) / columns;
        slotHeight = Math.max(44, (ch - 90 - (rows - 1) * 6) / rows);
        if (search == null) {
            search = new NebulaTextField(textRenderer, 0, 0, 100, 14, t("search"));
            search.setDrawsBackground(false);
            search.setTextShadow(false);
            search.setEditableColor(TEXT);
            search.setPlaceholder(t("search").copy().withColor(MUTED & 0xFFFFFF));
            search.setMaxLength(80);
            search.setTooltip(Tooltip.of(t("search_hint")));
            search.setChangedListener(value -> {
                query = value;
                panels.forEach(panel -> panel.offset = 0);
                refresh = true;
            });
        }
        // Reflow on a smaller viewport rather than stacking clamped windows on top of each other.
        if (panels.stream().anyMatch(panel -> panel.state().x + panelWidth > cw
                || panel.state().y + panel.height() > ch - 24)) resetPositions(false);
        rebuild();
    }

    private void rebuild() {
        boolean focusSearch = getFocused() == search;
        clearChildren();
        refresh = false;
        addDrawableChild(new NebulaButton(cw - 58, 8, 48, 20, () -> t("close"), () -> false, false, this::close));
        addDrawableChild(new NebulaButton(cw - 88, 8, 24, 20, () -> Text.literal("FX"),
                () -> core.configManager().areUiAnimationsEnabled(), false, () -> {
                    core.configManager().setUiAnimationsEnabled(!core.configManager().areUiAnimationsEnabled());
                    save();
                })).setTooltip(Tooltip.of(t("motion_hint")));
        addDrawableChild(new NebulaButton(cw - 146, 8, 52, 20, () -> t("layout"), () -> false, false,
                () -> resetPositions(true))).setTooltip(Tooltip.of(t("layout_hint")));
        var minus = addDrawableChild(new NebulaButton(cw - 228, 8, 20, 20, () -> Text.literal("−"),
                () -> false, false, () -> zoom(-.25)));
        minus.active = scale > 1.01;
        minus.setTooltip(Tooltip.of(t("zoom_out")));
        var plus = addDrawableChild(new NebulaButton(cw - 172, 8, 20, 20, () -> Text.literal("+"),
                () -> false, false, () -> zoom(.25)));
        plus.active = scale + .01 < Math.min(2.5, Math.min(width / 320.0, height / 240.0));
        plus.setTooltip(Tooltip.of(t("zoom_in")));
        int searchWidth = Math.min(240, cw - 154);
        search.setDimensionsAndPosition(searchWidth - 34, 14, 14, 40);
        addDrawableChild(search);
        addDrawableChild(new NebulaButton(searchWidth - 14, 35, 18, 20, () -> Text.literal("×"),
                () -> false, false, () -> search.setText(""))).setTooltip(Tooltip.of(t("clear_search")));
        addDrawableChild(new NebulaButton(searchWidth + 18, 34, 86, 22, () -> t("active"),
                () -> activeOnly, false, () -> {
                    activeOnly = !activeOnly;
                    panels.forEach(panel -> panel.offset = 0);
                    refresh = true;
                }));
        for (Panel panel : panels) buildPanel(panel);
        if (focusSearch) setInitialFocus(search);
    }

    private void buildPanel(Panel panel) {
        panel.widgets.clear();
        UiWindowConfig state = panel.state();
        int index = panel.category.ordinal();
        if (state.x < 0 || state.y < 0) {
            state.x = 10 + index % columns * (panelWidth + 8);
            state.y = 66 + index / columns * (slotHeight + 6);
        }
        state.x = Math.clamp(state.x, 6, Math.max(6, cw - panelWidth - 6));
        state.y = Math.clamp(state.y, 62, Math.max(62, ch - panel.height() - 24));
        List<Module> modules = panel.modules();
        panel.offset = Math.clamp(panel.offset, 0, Math.max(0, modules.size() - panel.capacity()));
        var header = new NebulaButton(state.x, state.y, panelWidth - 20, HEADER,
                () -> Text.literal(panel.category.getDisplayName()), () -> false, true, () -> collapse(panel));
        panel.widgets.add(addSelectableChild(header));
        header.setTooltip(Tooltip.of(t("window_hint")));
        panel.widgets.add(addSelectableChild(new NebulaButton(state.x + panelWidth - 20, state.y, 20, HEADER,
                () -> Text.literal(state.collapsed ? "+" : "−"), () -> false, false, () -> collapse(panel))));
        if (state.collapsed) return;
        for (int i = panel.offset; i < Math.min(modules.size(), panel.offset + panel.capacity()); i++) {
            Module module = modules.get(i);
            int ry = state.y + HEADER + 2 + (i - panel.offset) * ROW;
            var row = new ModuleRow(state.x + 2, ry, panelWidth - 22, module);
            panel.widgets.add(addSelectableChild(row));
            var settings = new NebulaButton(state.x + panelWidth - 20, ry, 18, ROW - 1,
                    () -> Text.literal(">"), () -> false, false, () -> settings(module));
            settings.setTooltip(Tooltip.of(t("module_settings", module.getName())));
            panel.widgets.add(addSelectableChild(settings));
        }
    }

    private void collapse(Panel panel) {
        panel.state().collapsed = !panel.state().collapsed;
        save();
        refresh = true;
    }

    private void settings(Module module) {
        dragging = null;
        client.setScreen(new NebulaScreen(this, core, module));
    }

    private void zoom(double amount) {
        core.configManager().setClickGuiScale(Math.round((scale + amount) * 4) / 4.0);
        resetPositions(false);
        save();
        init(width, height);
    }

    private void resetPositions(boolean persist) {
        for (Panel panel : panels) {
            panel.state().x = -1;
            panel.state().y = -1;
            if (persist) panel.state().collapsed = false;
        }
        refresh = true;
        if (persist) {
            rebuild();
            save();
        }
    }

    private void save() {
        boolean saved = core.configManager().save(core.moduleManager());
        error = !saved;
        status = t(saved ? "saved" : "save_failed");
    }

    @Override
    public void tick() {
        if (refresh) rebuild();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        save();
        if (!error) client.setScreen(parent);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.hasCtrl() && input.key() == GLFW.GLFW_KEY_F) {
            setInitialFocus(search);
            return true;
        }
        if (input.isEscape()) {
            if (search.isFocused() && !query.isEmpty()) search.setText("");
            else close();
            return true;
        }
        if (!search.isFocused() && NebulaUi.matchesOpenKey(input)) {
            NebulaUi.consumeShortcut();
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    private Click scaled(Click click) {
        return new Click(click.x() / scale, click.y() / scale, click.buttonInfo());
    }

    private Panel panelAt(double mx, double my) {
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel panel = panels.get(i);
            if (mx >= panel.state().x && mx < panel.state().x + panelWidth
                    && my >= panel.state().y && my < panel.state().y + panel.height()) return panel;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        Click local = scaled(click);
        Panel panel = panelAt(local.x(), local.y());
        if (panel == null) return super.mouseClicked(local, doubled);
        if (local.y() < panel.state().y + HEADER && local.x() < panel.state().x + panelWidth - 20) {
            if (click.button() == 1) collapse(panel);
            else if (click.button() == 0) {
                dragging = panel;
                dragX = local.x() - panel.state().x;
                dragY = local.y() - panel.state().y;
                panels.remove(panel);
                panels.add(panel);
                rebuild();
            }
            return true;
        }
        // The topmost window owns the click, even when windows overlap.
        for (ClickableWidget widget : panel.widgets) {
            if (widget.mouseClicked(local, doubled)) {
                setFocused(widget);
                setDragging(click.button() == 0);
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging == null) return super.mouseDragged(scaled(click), dx / scale, dy / scale);
        dragging.state().x = Math.clamp((int) (click.x() / scale - dragX), 6, cw - panelWidth - 6);
        dragging.state().y = Math.clamp((int) (click.y() / scale - dragY), 62,
                Math.max(62, ch - dragging.height() - 24));
        rebuild();
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging != null) {
            dragging = null;
            save();
            return true;
        }
        return super.mouseReleased(scaled(click));
    }

    @Override
    public void mouseMoved(double mx, double my) {
        super.mouseMoved(mx / scale, my / scale);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        Panel panel = panelAt(mx / scale, my / scale);
        if (panel == null || panel.state().collapsed || vertical == 0) return false;
        panel.offset = Math.clamp(panel.offset + (vertical > 0 ? -1 : 1), 0,
                Math.max(0, panel.modules().size() - panel.capacity()));
        refresh = true;
        return true;
    }

    @Override
    public void renderBackground(DrawContext context, int mx, int my, float delta) {
        context.fill(0, 0, width, height, client.world == null ? 0xE50D121B : 0x65070C12);
    }

    @Override
    public void render(DrawContext context, int mx, int my, float delta) {
        context.getMatrices().pushMatrix();
        context.getMatrices().scale(scale, scale);
        context.fill(6, 5, cw - 6, 59, 0xE519202B);
        context.drawText(textRenderer, "NEBULA", 12, 14, ACCENT, false);
        if (cw >= 440) context.drawText(textRenderer, "CLICKGUI", 62, 14, MUTED, false);
        context.drawCenteredTextWithShadow(textRenderer, Math.round(scale * 100) + "%", cw - 190, 14, MUTED);
        int sw = Math.min(240, cw - 154);
        context.fill(10, 34, sw + 6, 56, 0xFF101722);
        context.drawStrokedRectangle(10, 34, sw - 4, 22, search.isFocused() ? ACCENT : BORDER);
        long active = core.moduleManager().getModules().stream().filter(Module::isEnabled).count();
        if (cw > sw + 220) context.drawText(textRenderer, t("active_count", active,
                core.moduleManager().getModules().size()), sw + 114, 41, MUTED, false);
        for (Panel panel : panels) {
            context.createNewRootLayer();
            var state = panel.state();
            context.fill(state.x - 1, state.y - 1, state.x + panelWidth + 1, state.y + panel.height() + 1, 0xD3091018);
            context.fill(state.x, state.y, state.x + panelWidth, state.y + panel.height(), 0xE3212833);
            context.fill(state.x, state.y, state.x + panelWidth, state.y + 2, ACCENT);
            if (!state.collapsed && panel.modules().isEmpty()) {
                context.drawText(textRenderer, textRenderer.trimToWidth(t("empty").getString(), panelWidth - 10),
                        state.x + 5, state.y + HEADER + 7, MUTED, false);
            }
            int total = panel.modules().size();
            if (!state.collapsed && total > panel.capacity()) {
                int track = panel.height() - HEADER - 4;
                int thumb = Math.max(5, track * panel.capacity() / total);
                int offset = (track - thumb) * panel.offset / Math.max(1, total - panel.capacity());
                context.fill(state.x + panelWidth - 2, state.y + HEADER + 2 + offset,
                        state.x + panelWidth, state.y + HEADER + 2 + offset + thumb, ACCENT);
            }
            for (ClickableWidget widget : panel.widgets) widget.render(context, (int) (mx / scale), (int) (my / scale), delta);
            context.fill(state.x, state.y, state.x + panelWidth, state.y + 2, ACCENT);
        }
        context.createNewRootLayer();
        context.fill(6, ch - 23, cw - 6, ch - 5, 0xE519202B);
        Text footer = status == null ? t("click_hint") : status;
        context.drawText(textRenderer, textRenderer.trimToWidth(footer.getString(), cw - 24), 12, ch - 18,
                error ? 0xFFFF9A9F : MUTED, false);
        super.render(context, (int) (mx / scale), (int) (my / scale), delta);
        tooltips.render(children(), context, (int) (mx / scale), (int) (my / scale), cw, ch, dragging != null);
        context.getMatrices().popMatrix();
    }

    private final class Panel {
        final Category category;
        final List<ClickableWidget> widgets = new ArrayList<>();
        int offset;

        Panel(Category category) { this.category = category; }
        UiWindowConfig state() { return core.configManager().windowState(category.name()); }
        int capacity() { return Math.max(1, (slotHeight - HEADER - 4) / ROW); }
        int height() { return state().collapsed ? HEADER : HEADER + 4 + ROW * Math.max(1, Math.min(capacity(), modules().size())); }
        List<Module> modules() {
            String needle = query.strip().toLowerCase(Locale.ROOT);
            return core.moduleManager().getModules().stream().filter(module -> module.getCategory() == category)
                    .filter(module -> !activeOnly || module.isEnabled())
                    .filter(module -> (module.getName() + " " + module.getDescription() + " "
                            + category.getDisplayName()).toLowerCase(Locale.ROOT).contains(needle))
                    .sorted(Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER)).toList();
        }
    }

    private final class ModuleRow extends NebulaButton {
        private final Module module;
        ModuleRow(int x, int y, int width, Module module) {
            super(x, y, width, ROW - 1, () -> Text.literal(module.getName()), module::isEnabled, true, () -> {
                module.toggle();
                save();
                if (activeOnly) refresh = true;
            });
            this.module = module;
            setTooltip(Tooltip.of(Text.literal(module.getDescription()).append("\n").append(t("row_hint"))));
        }
        @Override
        protected boolean isValidClickButton(MouseInput input) { return input.button() == 0 || input.button() == 1; }
        @Override
        public void onClick(Click click, boolean doubled) {
            if (click.button() == 1) settings(module);
            else super.onClick(click, doubled);
        }
    }
}
