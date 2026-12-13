[13.12.2026 16:50] Cowrik: package dev.darkness.client.gui;

import dev.darkness.client.module.Module;
import dev.darkness.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

public final class EchoVisualsClient extends Screen {

    private static final String[] CATEGORIES = {
            "Combat", "Visuals", "HUD", "Player", "Movement", "Misc"
    };

    private static final int PURPLE = 0xFF9B72FF;
    private static final int MUTED = 0xFF9290A8;
    private static final int PANEL = 0xF0151522;
    private static final int CARD = 0xFF20202F;
    private static final int CARD_HOVER = 0xFF2A263B;
    private static final int ROW_HEIGHT = 43;

    private String category = "Visuals";
    private Module selected;
    private TextFieldWidget search;
    private int scroll;
    private long openedAt;
    private boolean showDetails;
    private Module bindingModule;

    public DarknessClickGui() {
        super(Text.literal("DARKNESS Ultimate"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        showDetails = width >= 720;

        int lx = listX();
        int lw = listWidth();

        search = new TextFieldWidget(
                textRenderer,
                lx + 7,
                panelY() + 57,
                Math.max(70, lw - 14),
                20,
                Text.literal("Search")
        );

        search.setPlaceholder(Text.literal("Поиск модулей..."));
        search.setMaxLength(64);
        addDrawableChild(search);
    }

    private int panelWidth() {
        return Math.max(220, Math.min(900, width - 24));
    }

    private int panelHeight() {
        return Math.max(220, Math.min(570, height - 24));
    }

    private int panelX() {
        return (width - panelWidth()) / 2;
    }

    private int panelY() {
        return (height - panelHeight()) / 2;
    }

    private int sidebarWidth() {
        return Math.min(140, Math.max(82, panelWidth() / 5));
    }

    private int detailsWidth() {
        return showDetails
                ? Math.min(205, Math.max(150, panelWidth() / 4))
                : 0;
    }

    private int listX() {
        return panelX() + sidebarWidth() + 14;
    }

    private int listWidth() {
        return Math.max(76,
                panelWidth() - sidebarWidth() - detailsWidth()
                        - (showDetails ? 46 : 28));
    }

    private int listTop() {
        return panelY() + 105;
    }

    private int listBottom() {
        return panelY() + panelHeight() - 43;
    }

    private int visibleRows() {
        return Math.max(1, (listBottom() - listTop()) / ROW_HEIGHT);
    }

    private List<Module> filteredModules() {
        String query = search == null
                ? ""
                : search.getText().trim().toLowerCase(Locale.ROOT);

        return ModuleManager.category(category).stream()
                .filter(m ->
                        m.name.toLowerCase(Locale.ROOT).contains(query)
                                || m.description.toLowerCase(Locale.ROOT).contains(query)
                )
                .toList();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();

        float progress = Math.min(1.0f, (now - openedAt) / 190.0f);
        float eased = 1.0f - (float) Math.pow(1.0f - progress, 3);

        int w = panelWidth();
        int h = panelHeight();
        int x = panelX();
        int y = panelY();

        int slide = (int) ((1.0f - eased) * 14);
        int py = y + slide;

        ctx.fillGradient(0, 0, width, height,
                0xE9080912, 0xF0120D20);

        drawBackdrop(ctx, now);

        ctx.fill(x - 1, py - 1, x + w + 1, py + h + 1, PURPLE);
        ctx.fill(x, py, x + w, py + h, PANEL);
        ctx.fill(x, py, x + sidebarWidth(), py + h, 0xF0181827);
[13.12.2026 16:50] Cowrik: ctx.drawText(textRenderer, "DARKNESS",
                x + 46, py + 14, 0xFFF4F0FF, false);

        ctx.drawText(textRenderer, "ULTIMATE CLIENT",
                x + 46, py + 27, MUTED, false);

        ctx.drawText(textRenderer, "MODULE CENTER",
                x + sidebarWidth() + 14, py + 16,
                0xFFF1EDFF, false);

        for (int i = 0; i < CATEGORIES.length; i++) {
            String c = CATEGORIES[i];
            int by = py + 76 + i * 34;

            boolean active = c.equals(category);
            boolean hover = inside(mouseX, mouseY,
                    x + 8, by, sidebarWidth() - 16, 28);

            if (active) {
                ctx.fill(x + 8, by,
                        x + sidebarWidth() - 8, by + 28,
                        0xFF49356E);
            } else if (hover) {
                ctx.fill(x + 8, by,
                        x + sidebarWidth() - 8, by + 28,
                        0xFF292638);
            }

            ctx.drawText(textRenderer, c,
                    x + 16, by + 8,
                    active ? 0xFFFFFFFF : MUTED, false);
        }

        int lx = listX();
        int lw = listWidth();
        int searchY = py + 53;

        ctx.fill(lx, searchY, lx + lw, searchY + 27, 0xFF20202E);

        if (search != null) {
            search.setX(lx + 7);
            search.setY(searchY + 3);
            search.setWidth(Math.max(60, lw - 14));
        }

        List<Module> modules = filteredModules();

        int maxScroll = Math.max(0, modules.size() - visibleRows());
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        ctx.drawText(textRenderer,
                category.toUpperCase(Locale.ROOT)
                        + " / " + modules.size() + " MODULES",
                lx, py + 84, MUTED, false);

        int top = py + 105;
        int bottom = py + h - 42;

        ctx.enableScissor(lx, top, lx + lw, bottom);

        for (int i = scroll;
             i < Math.min(modules.size(), scroll + visibleRows());
             i++) {

            Module m = modules.get(i);
            int ry = top + (i - scroll) * ROW_HEIGHT;

            boolean hover = inside(mouseX, mouseY, lx, ry, lw, 37);
            boolean active = m == selected;

            ctx.fill(lx, ry, lx + lw, ry + 37,
                    active ? 0xFF38304C
                            : hover ? CARD_HOVER : CARD);

            ctx.drawText(textRenderer, m.name,
                    lx + 9, ry + 6, 0xFFF0ECF8, false);

            String desc = textRenderer.trimToWidth(
                    m.description, Math.max(30, lw - 65));

            ctx.drawText(textRenderer, desc,
                    lx + 9, ry + 21, MUTED, false);

            String bindLabel = bindingModule == m
                    ? "PRESS KEY"
                    : keyName(m.keyCode());

            ctx.drawText(textRenderer, bindLabel,
                    lx + Math.max(12, lw - 105),
                    ry + 6, 0xFFAAA5BC, false);

            int tx = lx + lw - 43;

            ctx.fill(tx, ry + 10, tx + 35, ry + 27,
                    m.enabled() ? 0xFF7951C5 : 0xFF414151);
        }

        ctx.disableScissor();

        if (modules.isEmpty()) {
            ctx.drawCenteredTextWithShadow(
                    textRenderer,
                    Text.literal("Ничего не найдено"),
                    lx + lw / 2,
                    top + 12,
                    MUTED
            );
        }

        if (showDetails) {
            drawDetails(ctx, x, py, w, h, lx, lw);
        }

        ctx.drawText(textRenderer,
                "RIGHT SHIFT / ESC  •  CLOSE",
                x + 15, py + h - 22, MUTED, false);

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawDetails(
            DrawContext ctx,
            int x, int py, int w, int h,
            int lx, int lw) {

        int dx = lx + lw + 12;
        int dw = x + w - 14 - dx;
        int dy = py + 53;

        if (dw < 90) return;

        ctx.fill(dx, dy, dx + dw, py + h - 40, 0xFF1D1C2A);
[13.12.2026 16:50] Cowrik: ctx.drawText(textRenderer, "MODULE INFO",
                dx + 9, dy + 11, MUTED, false);

        if (selected != null && selected.category.equals(category)) {
            ctx.drawText(textRenderer, selected.name,
                    dx + 9, dy + 33, 0xFFF2EDFF, false);

            ctx.drawText(textRenderer,
                    selected.enabled() ? "ENABLED" : "DISABLED",
                    dx + 9, dy + 50, MUTED, false);

            drawWrapped(ctx, selected.description,
                    dx + 9, dy + 75, dw - 18, 10, 0xFFC0BDCF);

        } else {
            ctx.drawText(textRenderer, "Выбери модуль",
                    dx + 9, dy + 38, 0xFFE7E2F2, false);
        }
    }

    private void drawBackdrop(DrawContext ctx, long now) {
        for (int i = 0; i < 7; i++) {
            int px = (int) (width * (0.12 + i * 0.13)
                    + Math.sin(now / 1700.0 + i) * 24);

            int py = (int) (height * (0.18 + (i % 3) * 0.28)
                    + Math.cos(now / 2100.0 + i) * 18);

            ctx.fill(px, py, px + 2, py + 2, 0x668D65D9);
        }
    }

    private void drawWrapped(
            DrawContext ctx, String value,
            int x, int y, int maxWidth,
            int lineHeight, int color) {

        if (maxWidth <= 0) return;

        String remaining = value;
        int lineY = y;

        while (!remaining.isEmpty()
                && lineY < panelY() + panelHeight() - 45) {

            String line = textRenderer.trimToWidth(remaining, maxWidth);

            if (line.isEmpty()) break;

            ctx.drawText(textRenderer, line, x, lineY, color, false);

            remaining = remaining.substring(line.length()).stripLeading();
            lineY += lineHeight;
        }
    }

    private String keyName(int keyCode) {
        if (keyCode < 0) return "UNBOUND";

        String name = GLFW.glfwGetKeyName(keyCode, 0);

        return name != null
                ? name.toUpperCase(Locale.ROOT)
                : "KEY " + keyCode;
    }

    private boolean inside(
            double mx, double my,
            int x, int y, int w, int h) {

        return mx >= x && mx <= x + w
                && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(
            double mouseX, double mouseY, int button) {

        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            int lx = listX();
            int lw = listWidth();
            int top = listTop();

            if (inside(mouseX, mouseY, lx, top, lw,
                    Math.max(0, listBottom() - top))) {

                List<Module> modules = filteredModules();

                int row = (int) ((mouseY - top) / ROW_HEIGHT);
                int index = scroll + row;

                if (index >= 0 && index < modules.size()) {
                    selected = modules.get(index);
                    bindingModule = selected;
                    return true;
                }
            }
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            int x = panelX();
            int y = panelY();

            for (int i = 0; i < CATEGORIES.length; i++) {
                int by = y + 76 + i * 34;

                if (inside(mouseX, mouseY,
                        x + 8, by, sidebarWidth() - 16, 28)) {

                    category = CATEGORIES[i];
                    selected = null;
                    bindingModule = null;
                    scroll = 0;

                    return true;
                }
            }

            int lx = listX();
            int lw = listWidth();
            int top = listTop();

            if (inside(mouseX, mouseY, lx, top, lw,
                    Math.max(0, listBottom() - top))) {

                List<Module> modules = filteredModules();

                int row = (int) ((mouseY - top) / ROW_HEIGHT);
                int index = scroll + row;

                if (index >= 0 && index < modules.size()) {
                    Module module = modules.get(index);
                    selected = module;
[13.12.2026 16:50] Cowrik: if (mouseX >= lx + lw - 48) {
                        module.toggle();
                    }

                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX, double mouseY,
            double horizontalAmount, double verticalAmount) {

        if (inside(mouseX, mouseY,
                listX(), listTop(), listWidth(),
                Math.max(0, listBottom() - listTop()))) {

            int max = Math.max(
                    0, filteredModules().size() - visibleRows());

            scroll = Math.max(0, Math.min(max,
                    scroll - (int) Math.signum(verticalAmount) * 2));

            return true;
        }

        return super.mouseScrolled(
                mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(
            int keyCode, int scanCode, int modifiers) {

        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindingModule = null;
                return true;
            }

            if (keyCode == GLFW.GLFW_KEY_BACKSPACE
                    || keyCode == GLFW.GLFW_KEY_DELETE) {

                ModuleManager.bind(bindingModule, -1);
                bindingModule = null;

                return true;
            }

            ModuleManager.bind(bindingModule, keyCode);
            bindingModule = null;

            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE
                || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {

            close();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
