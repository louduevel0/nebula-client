package dev.nebula.ui;

import dev.nebula.core.NebulaCore;
import dev.nebula.module.Category;
import dev.nebula.module.Module;
import dev.nebula.setting.BooleanSetting;
import dev.nebula.setting.DoubleSetting;
import dev.nebula.setting.EnumSetting;
import dev.nebula.setting.ModeStringSetting;
import dev.nebula.setting.Setting;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import static dev.nebula.ui.NebulaButton.*;

/** Module browser and settings inspector. No duplicate module or setting state. */
public final class NebulaScreen extends Screen {
    private final Screen parent;
    private final NebulaCore core;
    private final boolean inspector;
    private final Map<Setting<?>, String> drafts = new LinkedHashMap<>();
    private final List<SettingRow> settingRows = new ArrayList<>();
    private final List<NumberEditor> editors = new ArrayList<>();
    private TextFieldWidget search;
    private String query = "";
    private Category category;
    private boolean activeOnly;
    private Module selected;
    private boolean detailOpen;
    private boolean binding;
    private boolean resetConfirm;
    private boolean refresh;
    private boolean suppressSearch;
    private int listOffset;
    private int settingsOffset;
    private int listCapacity;
    private int settingsCapacity;
    private int x, y, w, h, navWidth, bodyTop, bodyBottom, listX, listWidth, detailX, detailWidth;
    private boolean wide, compact;
    private float uiScale = 1;
    private int canvasWidth, canvasHeight;
    private final long openedAt = System.nanoTime();
    private long contentAt = System.nanoTime();
    private Object tooltipTarget;
    private long tooltipSince;
    private Text status = t("ready");
    private boolean error;

    public NebulaScreen(Screen parent, NebulaCore core) {
        this(parent, core, null);
    }

    public NebulaScreen(Screen parent, NebulaCore core, Module module) {
        super(Text.literal("Nebula"));
        this.parent = parent;
        this.core = core;
        inspector = module != null;
        selected = module;
    }

    static Text t(String key, Object... args) {
        return Text.translatable("ui.nebula." + key, args);
    }

    @Override
    protected void init() {
        // Enlarge the complete UI independently of Minecraft's GUI option.
        // Keep a minimum usable canvas on small windows or large vanilla GUI scales.
        uiScale = (float) Math.max(1, Math.min(inspector ? core.configManager().getClickGuiScale() : core.configManager().getUiScale(),
                Math.min(width / 320.0, height / 240.0)));
        canvasWidth = (int) (width / uiScale);
        canvasHeight = (int) (height / uiScale);
        x = Math.max(6, (canvasWidth - 1000) / 2);
        y = Math.max(6, (canvasHeight - 640) / 2);
        w = Math.min(1000, canvasWidth - x * 2);
        h = Math.min(640, canvasHeight - y * 2);
        wide = w >= 620;
        compact = h < 340;
        navWidth = wide ? 116 : 88;
        bodyTop = y + 52;
        bodyBottom = y + h - 32;
        listX = x + navWidth + 12;
        int contentWidth = w - navWidth - 24;
        listWidth = wide ? Math.max(190, contentWidth * 46 / 100) : contentWidth;
        detailX = wide ? listX + listWidth + 10 : listX;
        detailWidth = wide ? contentWidth - listWidth - 10 : contentWidth;
        if (inspector) {
            w = Math.min(420, canvasWidth - 12);
            h = Math.min(520, canvasHeight - 12);
            x = (canvasWidth - w) / 2;
            y = (canvasHeight - h) / 2;
            bodyTop = y + 52;
            bodyBottom = y + h - 32;
            detailX = x + 10;
            detailWidth = w - 20;
            listX = detailX;
            wide = true;
            compact = h < 440;
        }
        if (search == null) {
            search = new NebulaTextField(textRenderer, 0, 0, 100, 16, t("search"));
            search.setMaxLength(80);
            search.setDrawsBackground(false);
            search.setEditableColor(TEXT);
            search.setTextShadow(false);
            search.setPlaceholder(t("search").copy().withColor(MUTED & 0xFFFFFF));
            search.setTooltip(Tooltip.of(t("search_hint")));
            search.setChangedListener(value -> {
                if (suppressSearch) return;
                if (!commitDrafts()) {
                    suppressSearch = true;
                    search.setText(query);
                    suppressSearch = false;
                    return;
                }
                query = value;
                listOffset = 0;
                refresh = true;
            });
        }
        rebuild();
    }

    private List<Module> visibleModules() {
        String needle = query.strip().toLowerCase(Locale.ROOT);
        return core.moduleManager().getModules().stream()
                .filter(module -> category == null || module.getCategory() == category)
                .filter(module -> !activeOnly || module.isEnabled())
                .filter(module -> (module.getName() + " " + module.getDescription() + " "
                        + module.getCategory().getDisplayName()).toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    private void rebuild() {
        boolean searchFocused = getFocused() == search;
        clearChildren();
        settingRows.clear();
        editors.clear();
        refresh = false;
        contentAt = System.nanoTime();
        if (resetConfirm) {
            buildConfirmation();
            return;
        }
        button(x + w - 56, y + 12, 48, 22, () -> t("close"), () -> false, false, this::close);
        button(x + w - 86, y + 12, 24, 22, () -> Text.literal("FX"),
                () -> core.configManager().areUiAnimationsEnabled(), false, () -> {
                    if (!commitDrafts()) return;
                    core.configManager().setUiAnimationsEnabled(!core.configManager().areUiAnimationsEnabled());
                    save();
                }).setTooltip(Tooltip.of(t("motion_hint")));
        var zoomOut = button(x + w - 168, y + 12, 20, 22, () -> Text.literal("−"), () -> false, false,
                () -> changeScale(-.25));
        zoomOut.active = uiScale > 1.01;
        zoomOut.setTooltip(Tooltip.of(t("zoom_out")));
        var zoomIn = button(x + w - 112, y + 12, 20, 22, () -> Text.literal("+"), () -> false, false,
                () -> changeScale(.25));
        zoomIn.active = uiScale + .01 < Math.min(2.5, Math.min(width / 320.0, height / 240.0));
        zoomIn.setTooltip(Tooltip.of(t("zoom_in")));
        if (inspector) {
            buildDetail();
            return;
        }
        int navTop = bodyTop + (compact ? 0 : 20);
        int navHeight = Math.min(28, (bodyBottom - navTop - 24) / 7);
        nav(x + 8, navTop, navHeight, () -> t("all"), () -> category == null && !activeOnly,
                () -> filter(null, false));
        nav(x + 8, navTop + navHeight + 3, navHeight, () -> t("active"), () -> activeOnly,
                () -> filter(null, true));
        int i = 2;
        for (Category value : Category.values()) {
            nav(x + 8, navTop + i++ * (navHeight + 3), navHeight,
                    () -> Text.literal(value.getDisplayName()), () -> category == value,
                    () -> filter(value, false));
        }
        List<Module> modules = visibleModules();
        if (!modules.contains(selected)) {
            selected = modules.isEmpty() ? null : modules.getFirst();
            settingsOffset = 0;
            binding = false;
        }
        if (wide || !detailOpen || selected == null) buildList(modules);
        if ((wide || detailOpen) && selected != null) buildDetail();
        if (searchFocused && (wide || !detailOpen)) setInitialFocus(search);
    }

    private void nav(int nx, int ny, int height, Supplier<Text> label, BooleanSupplier selected, Runnable action) {
        button(nx, ny, navWidth - 12, height, label, selected, true, action);
    }

    private void filter(Category category, boolean activeOnly) {
        if (!commitDrafts()) return;
        this.category = category;
        this.activeOnly = activeOnly;
        listOffset = 0;
        settingsOffset = 0;
        detailOpen = false;
        binding = false;
        refresh = true;
    }

    private void buildList(List<Module> modules) {
        search.setDimensionsAndPosition(listWidth - 42, 16, listX + 10, bodyTop + 12);
        addDrawableChild(search);
        button(listX + listWidth - 25, bodyTop + 6, 20, 20,
                () -> Text.literal("×"), () -> false, false, () -> search.setText(""))
                .setTooltip(Tooltip.of(t("clear_search")));
        int rowHeight = compact ? 40 : 58;
        listCapacity = Math.max(1, (bodyBottom - bodyTop - 74) / rowHeight);
        listOffset = Math.clamp(listOffset, 0, Math.max(0, modules.size() - listCapacity));
        for (int i = listOffset; i < Math.min(modules.size(), listOffset + listCapacity); i++) {
            Module module = modules.get(i);
            int rowY = bodyTop + 50 + (i - listOffset) * rowHeight;
            addDrawableChild(new ModuleCard(listX, rowY, listWidth - 43, rowHeight - 5, module));
            button(listX + listWidth - 40, rowY, 36, rowHeight - 5,
                    () -> t(module.isEnabled() ? "on" : "off"), module::isEnabled, false,
                    () -> toggle(module)).asToggle().setTooltip(Tooltip.of(t("toggle_hint", module.getName())));
        }
        if (!modules.isEmpty()) {
            pager(listX, bodyBottom - 20, listWidth, listOffset, listCapacity, modules.size(),
                    () -> scrollList(-listCapacity), () -> scrollList(listCapacity));
        } else {
            button(listX + 8, bodyTop + 88, listWidth - 16, 22,
                    () -> t("clear_filters"), () -> false, false, () -> {
                        if (!commitDrafts()) return;
                        category = null;
                        activeOnly = false;
                        search.setText("");
                        refresh = true;
                    });
        }
    }

    private void buildDetail() {
        int dx = detailX + 10;
        int dw = detailWidth - 20;
        if (!wide) {
            button(dx, bodyTop + 2, 26, 18, () -> Text.literal("<"), () -> false, false, () -> {
                if (!commitDrafts()) return;
                detailOpen = false;
                binding = false;
                refresh = true;
            }).setTooltip(Tooltip.of(t("back_modules")));
        }
        int controlsY = bodyTop + (compact ? 31 : 77);
        int toggleWidth = Math.min(88, dw / 2 - 3);
        button(dx, controlsY, toggleWidth, 20,
                () -> t(selected.isEnabled() ? "on" : "off"), selected::isEnabled, false,
                () -> toggle(selected)).asToggle();
        button(dx + toggleWidth + 6, controlsY, dw - toggleWidth - 6, 20,
                () -> binding ? t("press_key") : t("key", selected.getKeyBinding().isUnbound()
                        ? t("unbound") : selected.getKeyBinding().getBoundKeyLocalizedText()),
                () -> binding, false, () -> {
                    if (commitDrafts()) {
                        binding = !binding;
                        message(t(binding ? "bind_hint" : "ready"), false);
                    }
                }).setTooltip(Tooltip.of(t("bind_hint")));
        int settingsTop = controlsY + 28;
        int rowHeight = compact ? 54 : 62;
        List<Setting<?>> settings = List.copyOf(selected.getSettings());
        settingsCapacity = Math.max(1, (bodyBottom - settingsTop - 24) / rowHeight);
        settingsOffset = Math.clamp(settingsOffset, 0, Math.max(0, settings.size() - settingsCapacity));
        for (int i = settingsOffset; i < Math.min(settings.size(), settingsOffset + settingsCapacity); i++) {
            Setting<?> setting = settings.get(i);
            int sy = settingsTop + (i - settingsOffset) * rowHeight;
            settingRows.add(new SettingRow(setting, sy));
            int controlY = sy + 25;
            if (setting instanceof BooleanSetting bool) {
                button(dx, controlY, dw, 20, () -> t(bool.booleanValue() ? "on" : "off"),
                        bool::booleanValue, false, () -> {
                            if (!commitDrafts()) return;
                            bool.setValue(!bool.booleanValue());
                            save();
                        }).asToggle().setTooltip(Tooltip.of(Text.literal(setting.getDescription())));
            } else if (setting instanceof EnumSetting<?> mode) {
                choices(dx, controlY, dw, setting,
                        java.util.Arrays.stream(mode.getValues()).map(Enum::name).toList());
            } else if (setting instanceof ModeStringSetting mode) {
                choices(dx, controlY, dw, setting, mode.getAllowed().stream().sorted().toList());
            } else {
                TextFieldWidget field = new NebulaTextField(textRenderer, dx + 5, controlY + 6,
                        dw - 45, 14, Text.literal(setting.getName()));
                field.setDrawsBackground(false);
                field.setTextShadow(false);
                field.setMaxLength(32);
                field.setEditableColor(TEXT);
                field.setText(drafts.getOrDefault(setting, String.valueOf(setting.getValue())));
                field.setTooltip(Tooltip.of(Text.literal(setting.getDescription() + " · " + setting.getTypeName())));
                field.setChangedListener(value -> {
                    drafts.put(setting, value);
                    field.setEditableColor(ACCENT);
                });
                editors.add(new NumberEditor(setting, field, controlY));
                addDrawableChild(field);
                button(dx + dw - 32, controlY, 32, 22, () -> Text.literal("OK"), () -> false, false,
                        this::commitDrafts).setTooltip(Tooltip.of(t("apply")));
            }
        }
        int pagerWidth = Math.min(92, dw / 2);
        pager(dx, bodyBottom - 20, pagerWidth, settingsOffset, settingsCapacity, settings.size(),
                () -> scrollSettings(-settingsCapacity), () -> scrollSettings(settingsCapacity));
        button(dx + pagerWidth + 6, bodyBottom - 20, dw - pagerWidth - 6, 20,
                () -> t("reset"), () -> false, false, this::resetSettings)
                .setTooltip(Tooltip.of(t("reset_hint")));
    }

    private void choices(int x, int y, int width, Setting<?> setting, List<String> values) {
        button(x, y, width, 20, () -> Text.literal(setting.getValue() + "  >"), () -> false, false, () -> {
            if (!commitDrafts() || values.isEmpty()) return;
            int next = (values.indexOf(String.valueOf(setting.getValue())) + 1) % values.size();
            setting.setValueFromString(values.get(next));
            save();
        }).setTooltip(Tooltip.of(Text.literal(setting.getDescription() + " · " + String.join(" / ", values))));
    }

    private void pager(int x, int y, int width, int offset, int capacity, int total, Runnable previous, Runnable next) {
        var prev = button(x, y, 20, 20, () -> Text.literal("<"), () -> false, false, previous);
        prev.active = offset > 0;
        prev.setTooltip(Tooltip.of(t("previous")));
        var following = button(x + width - 20, y, 20, 20, () -> Text.literal(">"), () -> false, false, next);
        following.active = offset + capacity < total;
        following.setTooltip(Tooltip.of(t("next")));
        addDrawable((context, mx, my, delta) -> {
            String range = total == 0 ? "0/0" : (offset + 1) + "–" + Math.min(total, offset + capacity) + "/" + total;
            context.drawCenteredTextWithShadow(textRenderer, range, x + width / 2, y + 6, MUTED);
        });
    }

    private NebulaButton button(int x, int y, int width, int height, Supplier<Text> label,
                                BooleanSupplier on, boolean left, Runnable action) {
        return addDrawableChild(new NebulaButton(x, y, width, height, label, on, left, action));
    }

    private void toggle(Module module) {
        if (!commitDrafts()) return;
        module.toggle();
        save();
        if (activeOnly) refresh = true;
    }

    private void changeScale(double amount) {
        if (!commitDrafts()) return;
        if (inspector) {
            core.configManager().setClickGuiScale(Math.round((uiScale + amount) * 4) / 4.0);
            core.configManager().resetWindowLayout();
        } else core.configManager().setUiScale(Math.round((uiScale + amount) * 4) / 4.0);
        save();
        init(width, height);
    }

    /** Invalid edits stay visible and prevent navigation from silently discarding them. */
    private boolean commitDrafts() {
        boolean valid = true;
        boolean changed = false;
        for (var entry : new ArrayList<>(drafts.entrySet())) {
            Setting<?> setting = entry.getKey();
            String input = entry.getValue().strip();
            if (setting instanceof DoubleSetting) input = input.replace(',', '.');
            boolean accepted = true;
            if (setting instanceof DoubleSetting) {
                try {
                    accepted = Double.isFinite(Double.parseDouble(input));
                } catch (NumberFormatException exception) {
                    accepted = false;
                }
            }
            if (accepted && setting.setValueFromString(input)) {
                drafts.remove(setting);
                changed = true;
                for (NumberEditor editor : editors) {
                    if (editor.setting == setting) {
                        // Setting the canonical/clamped value must not create another draft.
                        editor.field.setChangedListener(value -> { });
                        editor.field.setText(String.valueOf(setting.getValue()));
                        editor.field.setEditableColor(TEXT);
                        editor.field.setChangedListener(value -> {
                            drafts.put(setting, value);
                            editor.field.setEditableColor(ACCENT);
                        });
                    }
                }
            } else {
                valid = false;
                message(t("invalid", setting.getName()), true);
                for (NumberEditor editor : editors) {
                    if (editor.setting == setting) {
                        editor.field.setEditableColor(0xFFFF9A9F);
                        setFocused(editor.field);
                    }
                }
            }
        }
        if (changed) {
            boolean saved = core.configManager().save(core.moduleManager());
            if (valid) message(t(saved ? "saved" : "save_failed"), !saved);
        }
        return valid;
    }

    private void save() {
        boolean saved = core.configManager().save(core.moduleManager());
        message(t(saved ? "saved" : "save_failed"), !saved);
    }

    private void message(Text text, boolean error) {
        this.status = text;
        this.error = error;
    }

    private void resetSettings() {
        if (!commitDrafts()) return;
        resetConfirm = true;
        refresh = true;
    }

    private void buildConfirmation() {
        int mw = Math.min(w - 24, 320);
        int mx = (canvasWidth - mw) / 2;
        int my = (canvasHeight - 140) / 2;
        int bw = (mw - 30) / 2;
        button(mx + 10, my + 107, bw, 23, () -> t("cancel"), () -> false, false, () -> {
            resetConfirm = false;
            refresh = true;
        });
        button(mx + 20 + bw, my + 107, bw, 23, () -> t("confirm_reset"), () -> true, false, () -> {
            selected.getSettings().forEach(Setting::reset);
            resetConfirm = false;
            save();
            refresh = true;
        });
    }

    private void scrollList(int amount) {
        if (!commitDrafts()) return;
        listOffset = Math.clamp(listOffset + amount, 0, Math.max(0, visibleModules().size() - listCapacity));
        refresh = true;
    }

    private void scrollSettings(int amount) {
        if (!commitDrafts()) return;
        settingsOffset = Math.clamp(settingsOffset + amount, 0,
                Math.max(0, selected.getSettings().size() - settingsCapacity));
        refresh = true;
    }

    @Override
    public void tick() {
        if (refresh) rebuild();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        mouseX /= uiScale;
        mouseY /= uiScale;
        if (resetConfirm || binding || verticalAmount == 0 || mouseY < bodyTop || mouseY >= bodyBottom) return false;
        int amount = verticalAmount > 0 ? -1 : 1;
        if ((wide || detailOpen) && selected != null && mouseX >= detailX && mouseX < detailX + detailWidth) {
            scrollSettings(amount);
            return true;
        }
        if (mouseX >= listX && mouseX < listX + listWidth) {
            scrollList(amount);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (resetConfirm) {
            if (input.isEscape()) {
                resetConfirm = false;
                refresh = true;
                return true;
            }
            return super.keyPressed(input);
        }
        if (binding) {
            if (input.isEscape()) {
                binding = false;
                message(t("ready"), false);
            } else {
                bind(input.key() == GLFW.GLFW_KEY_BACKSPACE || input.key() == GLFW.GLFW_KEY_DELETE
                        ? InputUtil.UNKNOWN_KEY : InputUtil.fromKeyCode(input));
            }
            return true;
        }
        if (input.hasCtrl() && input.key() == GLFW.GLFW_KEY_F) {
            if (commitDrafts()) {
                detailOpen = false;
                rebuild();
                setInitialFocus(search);
            }
            return true;
        }
        if (input.isEnter() && editors.stream().anyMatch(editor -> editor.field.isFocused())) {
            commitDrafts();
            return true;
        }
        if (input.isEscape()) {
            if (!query.isEmpty() && getFocused() == search) search.setText("");
            else if (!wide && detailOpen && commitDrafts()) {
                detailOpen = false;
                refresh = true;
            } else close();
            return true;
        }
        if (!(getFocused() instanceof TextFieldWidget) && NebulaUi.matchesOpenKey(input)) {
            NebulaUi.consumeShortcut();
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (binding) {
            bind(InputUtil.Type.MOUSE.createFromCode(click.button()));
            return true;
        }
        return super.mouseClicked(scaleClick(click), doubled);
    }

    private Click scaleClick(Click click) {
        return new Click(click.x() / uiScale, click.y() / uiScale, click.buttonInfo());
    }

    @Override
    public boolean mouseReleased(Click click) {
        return super.mouseReleased(scaleClick(click));
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        return super.mouseDragged(scaleClick(click), deltaX / uiScale, deltaY / uiScale);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX / uiScale, mouseY / uiScale);
    }

    private void bind(InputUtil.Key key) {
        String translation = key.getTranslationKey();
        if (!key.equals(InputUtil.UNKNOWN_KEY)) {
            if (NebulaUi.isOpenKey(key)) {
                message(t("bind_conflict", "Nebula"), true);
                return;
            }
            for (Module module : core.moduleManager().getModules()) {
                if (module != selected && module.getKeyBinding().getBoundKeyTranslationKey().equals(translation)) {
                    message(t("bind_conflict", module.getName()), true);
                    return;
                }
            }
        }
        selected.getKeyBinding().setBoundKey(key);
        KeyBinding.updateKeysByCode();
        client.options.write();
        binding = false;
        save();
    }

    @Override
    public void close() {
        if (resetConfirm) {
            resetConfirm = false;
            refresh = true;
            return;
        }
        if (!commitDrafts()) return;
        save();
        // A failed write is actionable: keep the screen and its error visible.
        if (!error) client.setScreen(parent);
    }

    @Override
    public Text getNarratedTitle() {
        return t("narration");
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fillGradient(0, 0, width, height, client.world == null ? 0xF0080D18 : 0x65080D18,
                client.world == null ? 0xF0182034 : 0x65182034);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.getMatrices().pushMatrix();
        context.getMatrices().scale(uiScale, uiScale);
        context.getMatrices().translate(0, (1 - UiMotion.progress(openedAt, 260)) * 14);
        context.fill(x, y, x + w, y + h, 0xFF101725);
        if (!inspector) renderBlocks(context);
        context.drawStrokedRectangle(x, y, w, h, BORDER);
        context.fill(x + 1, y + 1, x + w - 1, y + 43, 0xFF172134);
        context.fill(x + 12, y + 12, x + 36, y + 34, 0xFF254443);
        context.drawCenteredTextWithShadow(textRenderer, "N", x + 24, y + 19, ACCENT);
        text(context, "NEBULA", x + 45, y + 13, TEXT);
        text(context, "CLIENT  /  1.21.11", x + 45, y + 26, MUTED);
        text(context, Math.round(uiScale * 100) + "%", x + w - 145, y + 20, MUTED);
        if (w >= 620) {
            long active = core.moduleManager().getModules().stream().filter(Module::isEnabled).count();
            text(context, t("active_count", active, core.moduleManager().getModules().size()).getString(),
                    x + 184, y + 20, ACCENT);
        }
        if (!inspector) context.fill(x + navWidth + 3, bodyTop - 2, x + navWidth + 4, bodyBottom, BORDER);
        if (!compact && !inspector) text(context, t("library").getString(), x + 12, bodyTop + 3, MUTED);
        if (!inspector && (wide || !detailOpen || selected == null)) {
            context.fill(listX + 2, bodyTop + 4, listX + listWidth - 2, bodyTop + 30, 0xFF1A2539);
            context.drawStrokedRectangle(listX + 2, bodyTop + 4, listWidth - 4, 26,
                    search.isFocused() ? ACCENT : BORDER);
            long active = visibleModules().stream().filter(Module::isEnabled).count();
            text(context, textRenderer.trimToWidth(t("results", visibleModules().size(), active).getString(), listWidth - 4),
                    listX + 2, bodyTop + 36, MUTED);
            if (visibleModules().isEmpty()) {
                text(context, t("empty").getString(), listX + 10, bodyTop + 62, TEXT);
            }
        }
        if ((wide || detailOpen) && selected != null) renderDetail(context);
        context.fill(x + 8, y + h - 26, x + w - 8, y + h - 25, BORDER);
        text(context, textRenderer.trimToWidth(binding && !error ? t("bind_hint").getString() : status.getString(),
                w - 28), x + 14, y + h - 17, error ? 0xFFFF9A9F : ACCENT);
        if (resetConfirm) renderConfirmation(context);
        super.render(context, (int) (mouseX / uiScale), (int) (mouseY / uiScale), deltaTicks);
        float contentProgress = UiMotion.progress(contentAt, 190);
        if (contentProgress < 1 && !resetConfirm) {
            context.fill(listX - 1, bodyTop, x + w - 8, bodyBottom,
                    (Math.round((1 - contentProgress) * 210) << 24) | 0x101725);
        }
        renderTooltip(context, (int) (mouseX / uiScale), (int) (mouseY / uiScale));
        context.getMatrices().popMatrix();
    }

    private void renderConfirmation(DrawContext context) {
        int mw = Math.min(w - 24, 320);
        int mx = (canvasWidth - mw) / 2;
        int my = (canvasHeight - 140) / 2;
        context.createNewRootLayer();
        context.fill(x, y, x + w, y + h, 0xD9080D18);
        context.fill(mx, my, mx + mw, my + 140, 0xFF172437);
        context.drawStrokedRectangle(mx, my, mw, 140, 0xFF568A83);
        var titleLines = textRenderer.wrapLines(t("reset_title", selected.getName()), mw - 24);
        for (int i = 0; i < titleLines.size(); i++) {
            context.drawText(textRenderer, titleLines.get(i), mx + 12, my + 13 + i * 11, TEXT, false);
        }
        var description = textRenderer.wrapLines(t("reset_hint"), mw - 24);
        for (int i = 0; i < description.size(); i++) {
            context.drawText(textRenderer, description.get(i), mx + 12, my + 42 + i * 11, MUTED, false);
        }
    }

    private void renderTooltip(DrawContext context, int mouseX, int mouseY) {
        Tooltip tooltip = null;
        Element target = null;
        for (Element child : children()) {
            if (!child.isMouseOver(mouseX, mouseY)) continue;
            if (child instanceof NebulaButton button) tooltip = button.nebulaTooltip();
            if (child instanceof NebulaTextField field) tooltip = field.nebulaTooltip();
            if (tooltip != null) {
                target = child;
                break;
            }
        }
        if (tooltipTarget != target) {
            tooltipTarget = target;
            tooltipSince = System.nanoTime();
        }
        if (tooltip == null || System.nanoTime() - tooltipSince < 650_000_000L || binding) return;
        var lines = tooltip.getLines(client);
        int tw = lines.stream().mapToInt(textRenderer::getWidth).max().orElse(0) + 12;
        int th = lines.size() * 11 + 10;
        int tx = Math.clamp(mouseX + 10, 4, Math.max(4, canvasWidth - tw - 4));
        int ty = mouseY + 14;
        if (ty + th > canvasHeight - 4) ty = Math.max(4, mouseY - th - 8);
        context.createNewRootLayer();
        context.fill(tx, ty, tx + tw, ty + th, 0xFA111E2E);
        context.drawStrokedRectangle(tx, ty, tw, th, 0xFF568A83);
        for (int i = 0; i < lines.size(); i++) {
            context.drawText(textRenderer, lines.get(i), tx + 6, ty + 5 + i * 11, TEXT, false);
        }
    }

    private void renderBlocks(DrawContext context) {
        double time = UiMotion.enabled() ? (System.nanoTime() - openedAt) / 1_000_000_000.0 : 0;
        for (int i = 0; i < 10; i++) {
            int size = 6 + i % 4 * 3;
            int cx = x + 24 + Math.floorMod(i * 83, Math.max(1, w - 48));
            int cy = y + 65 + Math.floorMod(i * 61, Math.max(1, h - 110));
            cx += (int) (Math.sin(time * .35 + i * 1.8) * 5);
            cy += (int) (Math.cos(time * .25 + i) * 7);
            int tint = i % 3 == 0 ? 0xA798ED : 0x78DCCB;
            for (int j = 0; j < size; j++) {
                // Three shaded voxel faces; quiet enough to sit behind the controls.
                context.fill(cx - size + j, cy + size + j, cx - size + j + 1, cy + 3 * size + j, 0x09000000 | tint);
                context.fill(cx + j, cy + 2 * size - j, cx + j + 1, cy + 4 * size - j, 0x11000000 | tint);
                context.fill(cx - j, cy + j, cx + j + 1, cy + j + 1, 0x16000000 | tint);
                context.fill(cx - size + j, cy + size + j, cx + size - j + 1, cy + size + j + 1, 0x16000000 | tint);
            }
        }
    }

    private void renderDetail(DrawContext context) {
        context.fill(detailX, bodyTop, detailX + detailWidth, bodyBottom - 23, 0xFF151F30);
        int dx = detailX + 10;
        int dw = detailWidth - 20;
        int titleX = !wide ? dx + 32 : dx;
        text(context, textRenderer.trimToWidth(selected.getName(), dw - (wide ? 0 : 32)),
                titleX, bodyTop + (compact ? 8 : 24), TEXT);
        if (!compact) {
            text(context, selected.getCategory().getDisplayName().toUpperCase(Locale.ROOT), dx, bodyTop + 7, ACCENT);
            var lines = textRenderer.wrapLines(Text.literal(selected.getDescription()), dw);
            for (int i = 0; i < Math.min(3, lines.size()); i++) {
                context.drawText(textRenderer, lines.get(i), dx, bodyTop + 40 + i * 10, MUTED, false);
            }
        }
        for (SettingRow row : settingRows) {
            text(context, textRenderer.trimToWidth(row.setting.getName(), dw), dx, row.y, TEXT);
            text(context, textRenderer.trimToWidth(row.setting.getDescription(), dw), dx, row.y + 12, MUTED);
        }
        for (NumberEditor editor : editors) {
            context.fill(dx, editor.y, dx + dw - 36, editor.y + 22, 0xFF0E1726);
            context.drawStrokedRectangle(dx, editor.y, dw - 36, 22,
                    editor.field.isFocused() ? ACCENT : BORDER);
        }
    }

    private void text(DrawContext context, String value, int x, int y, int color) {
        context.drawText(textRenderer, value, x, y, color, false);
    }

    private record SettingRow(Setting<?> setting, int y) { }
    private record NumberEditor(Setting<?> setting, TextFieldWidget field, int y) { }

    private final class ModuleCard extends NebulaButton {
        private final Module module;
        private final long createdAt = System.nanoTime();
        private long lastFrame = System.nanoTime();
        private float hoverAmount;

        ModuleCard(int x, int y, int width, int height, Module module) {
            super(x, y, width, height, () -> Text.literal(module.getName()), () -> selected == module,
                    true, () -> {
                        if (!commitDrafts()) return;
                        selected = module;
                        detailOpen = true;
                        settingsOffset = 0;
                        binding = false;
                        refresh = true;
                    });
            this.module = module;
            setTooltip(Tooltip.of(Text.literal(module.getDescription())));
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
            boolean chosen = selected == module;
            long now = System.nanoTime();
            hoverAmount = UiMotion.approach(hoverAmount, isHovered() ? 1 : 0,
                    Math.min(.1, (now - lastFrame) / 1_000_000_000.0));
            lastFrame = now;
            context.getMatrices().pushMatrix();
            context.getMatrices().translate((1 - UiMotion.progress(createdAt, 240)) * 10, 0);
            context.fill(getX(), getY(), getRight(), getBottom(),
                    chosen ? UiMotion.blend(0xFF203537, 0xFF2B4B4A, hoverAmount)
                            : UiMotion.blend(0xFF192438, 0xFF2B3D55, hoverAmount));
            context.drawStrokedRectangle(getX(), getY(), getWidth(), getHeight(),
                    isFocused() ? ACCENT : chosen ? 0xFF49736D : BORDER);
            if (chosen) context.fill(getX(), getY(), getX() + 2, getBottom(), ACCENT);
            text(context, textRenderer.trimToWidth(module.getName(), getWidth() - 16),
                    getX() + 8, getY() + 7, TEXT);
            text(context, module.getCategory().getDisplayName(), getX() + 8, getY() + 20, ACCENT);
            if (!compact) text(context, textRenderer.trimToWidth(module.getDescription(), getWidth() - 16),
                    getX() + 8, getY() + 36, MUTED);
            context.getMatrices().popMatrix();
        }
    }
}
