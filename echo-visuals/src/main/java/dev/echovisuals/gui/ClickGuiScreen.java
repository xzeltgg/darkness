package dev.echovisuals.gui;

import dev.echovisuals.EchoVisualsClient;
import dev.echovisuals.config.ConfigManager;
import dev.echovisuals.feature.Category;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.feature.Features;
import dev.echovisuals.setting.BoolSetting;
import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.setting.NumberSetting;
import dev.echovisuals.setting.Setting;
import dev.echovisuals.util.Draw;
import dev.echovisuals.util.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/**
 * The main menu: categories and feature list on the left, settings of the selected feature on the right.
 * Left click on a row selects it, the switch (or right click) turns it on and off.
 */
public class ClickGuiScreen extends Screen {
    private static final int MAX_WIDTH = 440;
    private static final int MAX_HEIGHT = 268;
    private static final int HEADER = 26;
    private static final int LEFT_WIDTH = 124;
    private static final int ROW = 16;
    private static final int SETTING_ROW = 24;

    private record Rect(int x, int y, int w, int h) {
        boolean has(double mx, double my) {
            return Draw.inside(mx, my, x, y, w, h);
        }
    }

    private int wx;
    private int wy;
    private int ww;
    private int wh;

    private Category category = Category.HUD;
    private Feature selected;
    private NumberSetting dragging;

    public ClickGuiScreen() {
        super(Text.literal("DARKNESS"));
    }

    @Override
    protected void init() {
        ww = Math.min(MAX_WIDTH, width - 16);
        wh = Math.min(MAX_HEIGHT, height - 16);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        ensureSelection();
    }

    private void ensureSelection() {
        List<Feature> list = Features.byCategory(category);
        if (selected == null || selected.category != category) {
            selected = list.isEmpty() ? null : list.get(0);
        }
    }

    // ---- layout ----------------------------------------------------------------------------

    private Rect editRect() {
        int w = Draw.width("Edit HUD") + 14;
        return new Rect(wx + ww - 10 - w, wy + 6, w, 14);
    }

    private Rect themeRect() {
        Rect edit = editRect();
        return new Rect(edit.x() - 6 - 14, wy + 6, 14, 14);
    }

    private Rect tabRect(int index) {
        int tabWidth = (LEFT_WIDTH - 8) / Category.values().length;
        return new Rect(wx + 4 + index * tabWidth, wy + HEADER + 4, tabWidth - 2, 16);
    }

    private Rect featureRect(int index) {
        return new Rect(wx + 4, wy + HEADER + 28 + index * ROW, LEFT_WIDTH - 8, ROW - 1);
    }

    private Rect switchRect(Rect row) {
        return new Rect(row.x() + row.w() - 22, row.y() + (row.h() - 8) / 2, 18, 8);
    }

    private int contentX() {
        return wx + LEFT_WIDTH + 14;
    }

    private int contentWidth() {
        return ww - LEFT_WIDTH - 28;
    }

    private Rect settingRect(int index) {
        return new Rect(contentX(), wy + HEADER + 46 + index * SETTING_ROW, contentWidth(), SETTING_ROW - 2);
    }

    // ---- drawing ---------------------------------------------------------------------------

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x88000000);

        context.fill(wx, wy, wx + ww, wy + wh, Draw.BG_DARK);
        context.fill(wx, wy, wx + ww, wy + HEADER, 0xFF14141E);
        context.fill(wx, wy + HEADER - 1, wx + ww, wy + HEADER, Theme.accent());
        context.fill(wx + LEFT_WIDTH, wy + HEADER, wx + LEFT_WIDTH + 1, wy + wh, 0xFF22222E);

        drawHeader(context, mouseX, mouseY);
        drawLeft(context, mouseX, mouseY);
        drawRight(context, mouseX, mouseY);

        Draw.text(context, "Right Shift / Esc - close   |   Right click on a feature - toggle",
                wx + 8, wy + wh - 12, 0xFF5A5A6E);
    }

    private void drawHeader(DrawContext context, int mouseX, int mouseY) {
        Draw.text(context, "DARKNESS", wx + 10, wy + 9, Theme.accent());
        Draw.text(context, "v1.0", wx + 10 + Draw.width("DARKNESS") + 6, wy + 9, Draw.TEXT_DIM);

        Rect edit = editRect();
        context.fill(edit.x(), edit.y(), edit.x() + edit.w(), edit.y() + edit.h(),
                edit.has(mouseX, mouseY) ? Theme.accent() : Theme.accentDim());
        Draw.centeredText(context, "Edit HUD", edit.x(), edit.y() + 3, edit.w(), Draw.TEXT);

        Rect theme = themeRect();
        context.fill(theme.x(), theme.y(), theme.x() + theme.w(), theme.y() + theme.h(), Theme.accent());
        Draw.outline(context, theme.x(), theme.y(), theme.w(), theme.h(),
                theme.has(mouseX, mouseY) ? 0xFFFFFFFF : 0x55FFFFFF);
    }

    private void drawLeft(DrawContext context, int mouseX, int mouseY) {
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            Rect tab = tabRect(i);
            boolean active = categories[i] == category;
            if (active) {
                context.fill(tab.x(), tab.y(), tab.x() + tab.w(), tab.y() + tab.h(), Theme.accentDim());
            } else if (tab.has(mouseX, mouseY)) {
                context.fill(tab.x(), tab.y(), tab.x() + tab.w(), tab.y() + tab.h(), 0x18FFFFFF);
            }
            Draw.centeredText(context, categories[i].label, tab.x(), tab.y() + 4, tab.w(),
                    active ? Theme.accent() : Draw.TEXT_DIM);
        }

        List<Feature> list = Features.byCategory(category);
        for (int i = 0; i < list.size(); i++) {
            Feature feature = list.get(i);
            Rect row = featureRect(i);
            boolean isSelected = feature == selected;

            if (isSelected) {
                context.fill(row.x(), row.y(), row.x() + row.w(), row.y() + row.h(), 0x26FFFFFF);
                context.fill(row.x(), row.y(), row.x() + 2, row.y() + row.h(), Theme.accent());
            } else if (row.has(mouseX, mouseY)) {
                context.fill(row.x(), row.y(), row.x() + row.w(), row.y() + row.h(), 0x14FFFFFF);
            }

            Draw.text(context, feature.name, row.x() + 8, row.y() + 4,
                    feature.isEnabled() ? Draw.TEXT : Draw.TEXT_DIM);
            Rect sw = switchRect(row);
            Draw.toggle(context, sw.x(), sw.y(), feature.isEnabled());
        }
    }

    private void drawRight(DrawContext context, int mouseX, int mouseY) {
        int cx = contentX();
        int cw = contentWidth();

        if (selected == null) {
            return;
        }

        Draw.text(context, selected.name, cx, wy + HEADER + 10, Draw.TEXT);
        Draw.text(context, selected.description, cx, wy + HEADER + 22, Draw.TEXT_DIM);
        context.fill(cx, wy + HEADER + 36, cx + cw, wy + HEADER + 37, 0xFF22222E);

        List<Setting> settings = selected.settings();
        if (settings.isEmpty()) {
            Draw.text(context, "No settings", cx, wy + HEADER + 46, 0xFF5A5A6E);
            return;
        }

        for (int i = 0; i < settings.size(); i++) {
            Setting setting = settings.get(i);
            Rect row = settingRect(i);
            if (row.has(mouseX, mouseY)) {
                context.fill(row.x() - 4, row.y(), row.x() + row.w() + 4, row.y() + row.h(), 0x10FFFFFF);
            }

            if (setting instanceof BoolSetting bool) {
                Draw.text(context, bool.name, row.x(), row.y() + (row.h() - 8) / 2, Draw.TEXT);
                Draw.toggle(context, row.x() + row.w() - 18, row.y() + (row.h() - 8) / 2, bool.get());
            } else if (setting instanceof NumberSetting number) {
                Draw.text(context, number.name, row.x(), row.y() + 1, Draw.TEXT);
                String value = number.display();
                Draw.text(context, value, row.x() + row.w() - Draw.width(value), row.y() + 1, Draw.TEXT_DIM);

                int trackY = row.y() + 14;
                context.fill(row.x(), trackY, row.x() + row.w(), trackY + 4, Draw.TRACK);
                int filled = (int) Math.round(row.w() * number.progress());
                context.fill(row.x(), trackY, row.x() + filled, trackY + 4, Theme.accent());
                int knobX = row.x() + filled;
                context.fill(knobX - 2, trackY - 2, knobX + 2, trackY + 6, 0xFFFFFFFF);
            } else if (setting instanceof ModeSetting mode) {
                Draw.text(context, mode.name, row.x(), row.y() + (row.h() - 8) / 2, Draw.TEXT);
                int bw = 100;
                int bx = row.x() + row.w() - bw;
                int by = row.y() + (row.h() - 14) / 2;
                context.fill(bx, by, bx + bw, by + 14, 0xFF1C1C28);
                Draw.centeredText(context, "<  " + mode.get() + "  >", bx, by + 3, bw, Theme.accent());
            }
        }
    }

    // ---- input -----------------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (editRect().has(mouseX, mouseY)) {
                client.setScreen(new HudEditorScreen(this));
                return true;
            }
            if (themeRect().has(mouseX, mouseY)) {
                Theme.next();
                return true;
            }

            Category[] categories = Category.values();
            for (int i = 0; i < categories.length; i++) {
                if (tabRect(i).has(mouseX, mouseY)) {
                    category = categories[i];
                    selected = null;
                    ensureSelection();
                    return true;
                }
            }
        }

        List<Feature> list = Features.byCategory(category);
        for (int i = 0; i < list.size(); i++) {
            Rect row = featureRect(i);
            if (!row.has(mouseX, mouseY)) {
                continue;
            }
            Feature feature = list.get(i);
            if (button == 1 || (button == 0 && switchRect(row).has(mouseX, mouseY))) {
                feature.toggle();
            } else if (button == 0) {
                selected = feature;
            }
            return true;
        }

        if (selected != null) {
            List<Setting> settings = selected.settings();
            for (int i = 0; i < settings.size(); i++) {
                Rect row = settingRect(i);
                if (!row.has(mouseX, mouseY)) {
                    continue;
                }
                Setting setting = settings.get(i);
                if (setting instanceof BoolSetting bool && button == 0) {
                    bool.toggle();
                } else if (setting instanceof ModeSetting mode) {
                    if (button == 0) {
                        mode.cycle(1);
                    } else if (button == 1) {
                        mode.cycle(-1);
                    }
                } else if (setting instanceof NumberSetting number && button == 0) {
                    dragging = number;
                    updateSlider(number, i, mouseX);
                }
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging != null && selected != null) {
            int index = selected.settings().indexOf(dragging);
            if (index >= 0) {
                updateSlider(dragging, index, mouseX);
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateSlider(NumberSetting number, int index, double mouseX) {
        Rect row = settingRect(index);
        double t = (mouseX - row.x()) / (double) row.w();
        t = Math.max(0.0, Math.min(1.0, t));
        number.set(number.min() + t * (number.max() - number.min()));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (EchoVisualsClient.menuKey != null && EchoVisualsClient.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        ConfigManager.save();
        super.close();
    }
}
