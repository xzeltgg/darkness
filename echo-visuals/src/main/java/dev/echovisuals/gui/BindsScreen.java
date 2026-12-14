package dev.echovisuals.gui;

import dev.echovisuals.config.BindManager;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.feature.Features;
import dev.echovisuals.util.Draw;
import dev.echovisuals.util.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class BindsScreen extends Screen {
    private String listening;
    private int scroll;

    public BindsScreen() {
        super(Text.literal("Binds"));
    }

    private int cols() {
        return width < 560 ? 2 : 3;
    }

    private int cellW() {
        return (width - 40 - (cols() - 1) * 6) / cols();
    }

    private int top() {
        return 44;
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xE00A0C18);
        Draw.text(g, "Binds", 20, 12, Theme.accent());
        String hint = listening == null
                ? "Click a module, then press a key. Right click clears. Esc closes."
                : "Press a key for " + listening + "  (Backspace clears, Esc cancels)";
        Draw.text(g, hint, 20, 26, Draw.TEXT_DIM);

        List<Feature> list = Features.all();
        int cols = cols();
        int cw = cellW();
        int ch = 20;
        int rows = (list.size() + cols - 1) / cols;
        int viewH = height - top() - 10;
        int maxScroll = Math.max(0, rows * (ch + 4) - viewH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        g.enableScissor(0, top(), width, top() + viewH);
        for (int i = 0; i < list.size(); i++) {
            Feature f = list.get(i);
            int cx = 20 + (i % cols) * (cw + 6);
            int cy = top() + (i / cols) * (ch + 4) - scroll;
            boolean over = hit(mx, my, cx, cy, cw, ch) && my >= top() && my < top() + viewH;
            boolean ls = f.name.equals(listening);
            g.fill(cx, cy, cx + cw, cy + ch, ls ? 0xCC2A2E66 : (over ? 0xCC20244A : 0xCC14172E));
            Draw.text(g, f.name, cx + 6, cy + 6, f.isEnabled() ? Theme.accent() : Draw.TEXT);
            int key = BindManager.get(f.name);
            String k = ls ? "..." : (key < 0 ? "-" : BindManager.keyName(key));
            Draw.text(g, k, cx + cw - 6 - Draw.width(k), cy + 6, ls ? 0xFFFFFFFF : Draw.TEXT_DIM);
        }
        g.disableScissor();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        List<Feature> list = Features.all();
        int cols = cols();
        int cw = cellW();
        int ch = 20;
        int viewH = height - top() - 10;
        if (my >= top() && my < top() + viewH) {
            for (int i = 0; i < list.size(); i++) {
                int cx = 20 + (i % cols) * (cw + 6);
                int cy = top() + (i / cols) * (ch + 4) - scroll;
                if (hit(mx, my, cx, cy, cw, ch)) {
                    String name = list.get(i).name;
                    if (button == 1) {
                        BindManager.set(name, -1);
                        listening = null;
                    } else {
                        listening = name;
                    }
                    return true;
                }
            }
        }
        listening = null;
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll -= (int) (vertical * 18);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                listening = null;
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                BindManager.set(listening, -1);
                listening = null;
            } else {
                BindManager.set(listening, keyCode);
                listening = null;
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
