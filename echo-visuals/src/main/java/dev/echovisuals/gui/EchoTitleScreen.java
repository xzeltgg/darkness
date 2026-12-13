package dev.echovisuals.gui;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public final class EchoTitleScreen extends Screen {
    private static final int ACC1 = 0x8B5CFF;
    private static final int ACC2 = 0x2DD4FF;
    private static final int N = 70;
    private static final String[] LABELS = {
            "Одиночная игра", "Сетевая игра", "Настройки", "Выбор версии", "Настройки графики", "Выход"
    };
    private static final String[] HINTS = {
            "Создать новый мир или продолжить сохранённый",
            "Подключиться к серверу",
            "Управление, звук, язык и остальное",
            "Сведения о версии игры и загрузчике",
            "Дальность прорисовки, FPS, яркость, FOV",
            "Закрыть игру"
    };

    private enum Panel { NONE, GRAPHICS, VERSION }

    private final float[] px = new float[N];
    private final float[] py = new float[N];
    private final float[] pv = new float[N];
    private final float[] ps = new float[N];
    private final float[] pp = new float[N];
    private final float[] hover = new float[6];
    private final float[] press = new float[6];
    private final float[] hv = new float[16];
    private final float[] tg = new float[2];

    private long openMs = System.currentTimeMillis();
    private long lastNs = System.nanoTime();
    private float dt;
    private float t;
    private Panel panel = Panel.NONE;
    private Panel shown = Panel.NONE;
    private float panelAnim;
    private Runnable pending;
    private long pendingMs;
    private int bx, by, bw, bh, gap;

    public EchoTitleScreen() {
        super(Text.literal("DARKNESS"));
        Random r = new Random(1337);
        for (int i = 0; i < N; i++) {
            px[i] = r.nextFloat();
            py[i] = r.nextFloat();
            pv[i] = 0.012f + r.nextFloat() * 0.03f;
            ps[i] = r.nextFloat();
            pp[i] = r.nextFloat() * 6.28f;
        }
    }

    @Override
    protected void init() {
        openMs = System.currentTimeMillis();
        pending = null;
        panel = Panel.NONE;
        shown = Panel.NONE;
        panelAnim = 0f;
        Arrays.fill(hover, 0f);
        Arrays.fill(press, 0f);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (pending != null && System.currentTimeMillis() - pendingMs >= 170) {
            Runnable r = pending;
            pending = null;
            r.run();
        }
    }

    // ---------------------------------------------------------------- render

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        long now = System.nanoTime();
        dt = Math.min(0.1f, (now - lastNs) / 1_000_000_000f);
        lastNs = now;
        t = (System.currentTimeMillis() - openMs) / 1000f;
        layout();

        drawBackground(g, mx, my);
        if (width >= 520) drawOrb(g);

        boolean modal = panel != Panel.NONE;
        panelAnim += ((modal ? 1f : 0f) - panelAnim) * Math.min(1f, dt * 10f);
        if (!modal && panelAnim < 0.01f) {
            panelAnim = 0f;
            shown = Panel.NONE;
        }

        drawMain(g, mx, my, modal);
        if (panelAnim > 0.01f && shown != Panel.NONE) drawPanel(g, mx, my);

        String name = MinecraftClient.getInstance().getSession().getUsername();
        text(g, "DARKNESS Client", 10, height - 14, 1f, withAlpha(0x7F86B0, 200), false);
        String pn = "Игрок: " + name;
        text(g, pn, width - 10 - textRenderer.getWidth(pn), height - 14, 1f, withAlpha(0x7F86B0, 200), false);

        if (t < 0.5f) g.fill(0, 0, width, height, argb((int) ((1f - t / 0.5f) * 255), 0, 0, 0));
        if (pending != null) {
            float k = Math.min(1f, (System.currentTimeMillis() - pendingMs) / 170f);
            g.fill(0, 0, width, height, argb((int) (k * 255), 0, 0, 0));
        }
    }

    private void layout() {
        bw = clamp((int) (width * 0.26f), 150, 230);
        bh = clamp((height - 120) / 7, 18, 30);
        gap = Math.max(3, bh / 4);
        int total = 6 * bh + 5 * gap;
        bx = Math.max(20, (int) (width * 0.08f));
        by = Math.max(70, (height - total) / 2 + 18);
    }

    private void drawBackground(DrawContext g, int mx, int my) {
        g.fillGradient(0, 0, width, height, 0xFF080A18, 0xFF1A1038);
        for (int x = 0; x < width; x += 6) {
            float u = x / (float) width;
            float wave = (float) (Math.sin(u * 6f + t * 0.5f) * 0.5 + Math.sin(u * 11f - t * 0.35f) * 0.5);
            int top = (int) (height * (0.35f + 0.12f * wave));
            int bot = top + (int) (height * 0.3f);
            int c = lerp(ACC2, ACC1, (wave + 1f) / 2f);
            g.fillGradient(x, top, x + 6, bot, withAlpha(c, 0), withAlpha(c, 44));
            g.fillGradient(x, bot, x + 6, bot + height / 6, withAlpha(c, 44), withAlpha(c, 0));
        }
        g.fillGradient(0, height * 2 / 3, width, height, 0x00000000, 0xAA02030A);

        float par = (mx - width / 2f) / Math.max(1f, width) * 12f;
        for (int i = 0; i < N; i++) {
            py[i] -= pv[i] * dt;
            if (py[i] < -0.02f) {
                py[i] = 1.02f;
                px[i] = (float) Math.random();
            }
            float x = px[i] * width + (float) Math.sin(t * 0.7f + pp[i]) * 6f + par * ps[i];
            float y = py[i] * height;
            float tw = (float) (0.5 + 0.5 * Math.sin(t * 2f + pp[i]));
            int a = (int) (50 + 150 * tw);
            int size = ps[i] > 0.7f ? 2 : 1;
            int col = lerp(0xFFFFFF, ps[i] > 0.5f ? ACC2 : ACC1, 0.5f);
            if (ps[i] > 0.9f) g.fill((int) x - 1, (int) y - 1, (int) x + 4, (int) y + 4, withAlpha(col, 22));
            g.fill((int) x, (int) y, (int) x + size, (int) y + size, withAlpha(col, a));
        }
    }

    private void drawOrb(DrawContext g) {
        int cx = (int) (width * 0.70f);
        int cy = (int) (height * 0.5f);
        int R = (int) Math.min(width * 0.22f, height * 0.3f);
        float pulse = (float) (0.5 + 0.5 * Math.sin(t * 1.2f));
        disc(g, cx, cy, (int) (R * 1.15f), withAlpha(ACC1, 10));
        disc(g, cx, cy, (int) (R * 0.9f), withAlpha(lerp(ACC1, ACC2, pulse), 14));
        disc(g, cx, cy, (int) (R * 0.6f), withAlpha(ACC2, 18));
        for (int k = 0; k < 3; k++) {
            float rad = R * (0.55f + 0.22f * k);
            int count = 28 + 8 * k;
            float ang0 = t * (0.4f + 0.15f * k) * (k % 2 == 0 ? 1f : -1f);
            for (int i = 0; i < count; i++) {
                float a = ang0 + i * 6.2832f / count;
                int x = cx + (int) (Math.cos(a) * rad);
                int y = cy + (int) (Math.sin(a) * rad * 0.9f);
                int s = i % 7 == 0 ? 3 : 2;
                int col = lerp(ACC1, ACC2, (float) (k / 2f * 0.6f + 0.4f * Math.sin(a * 2f + t)));
                g.fill(x, y, x + s, y + s, withAlpha(col, 150));
            }
        }
    }

    private void drawMain(DrawContext g, int mx, int my, boolean modal) {
        float te = ease((t - 0.05f) / 0.5f);
        drawTitle(g, bx - (int) ((1f - te) * 30f), by - 56, te);
        text(g, "CLIENT  •  Minecraft " + MinecraftClient.getInstance().getGameVersion(),
                bx + 1 - (1f - te) * 30f, by - 24, 1f, withAlpha(0x9AA0C8, (int) (200 * te)), false);

        for (int i = 0; i < 6; i++) {
            int y = by + i * (bh + gap);
            float e = ease((t - 0.15f - i * 0.07f) / 0.4f);
            boolean over = !modal && pending == null && inside(mx, my, bx, y, bw, bh);
            hover[i] += ((over ? 1f : 0f) - hover[i]) * Math.min(1f, dt * 14f);
            press[i] = Math.max(0f, press[i] - dt * 5f);
            drawButton(g, i, y, e);
        }

        int best = -1;
        float bestV = 0.3f;
        for (int i = 0; i < 6; i++) {
            if (hover[i] > bestV) {
                bestV = hover[i];
                best = i;
            }
        }
        if (best >= 0) {
            String hint = HINTS[best];
            int a = (int) (255 * bestV);
            text(g, hint, (width - textRenderer.getWidth(hint)) / 2f, height - 34, 1f, withAlpha(0xDDE0FF, a), true);
        }
    }

    private void drawTitle(DrawContext g, int x, int y, float e) {
        String s = "DARKNESS";
        float sc = 3f;
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            float w = (float) Math.sin(t * 2f - i * 0.5f);
            int col = withAlpha(lerp(ACC1, ACC2, w * 0.5f + 0.5f), (int) (255 * e));
            float yo = w * 1.5f;
            text(g, ch, cx + 1, y + yo + 1, sc, withAlpha(0x000000, (int) (120 * e)), false);
            text(g, ch, cx, y + yo, sc, col, false);
            cx += (int) ((textRenderer.getWidth(ch) + 1) * sc);
        }
    }

    private void drawButton(DrawContext g, int i, int y, float e) {
        float h = hover[i];
        float p = press[i];
        int inset = (int) (p * 2f);
        int x = bx - (int) ((1f - e) * 40f) + (int) (h * 6f);
        int w = bw - inset * 2;
        int hh = bh - inset * 2;
        int xx = x + inset;
        int yy = y + inset;
        int a = (int) (255 * e);
        if (h > 0.02f) rr(g, xx - 2, yy - 2, w + 4, hh + 4, 7, withAlpha(lerp(ACC1, ACC2, h), (int) (70 * h * e)));
        rr(g, xx, yy, w, hh, 5, withAlpha(lerp(0x12142A, 0x24285A, h), (int) (215 * e)));
        int barH = Math.max(6, hh - 10);
        int barY = yy + (hh - barH) / 2;
        int ba = (int) ((90 + 165 * h) * e);
        g.fillGradient(xx + 3, barY, xx + 5, barY + barH, withAlpha(ACC1, ba), withAlpha(ACC2, ba));
        int iconS = Math.max(10, (int) (hh * 0.62f));
        drawIcon(g, i, xx + 12 + iconS / 2, yy + hh / 2, iconS, h, withAlpha(lerp(0xA8B0D8, ACC2, h), a));
        text(g, LABELS[i], xx + 12 + iconS + 10, yy + (hh - 9) / 2f, 1f,
                withAlpha(lerp(0xC4C8E4, 0xFFFFFF, h), a), true);
        if (h > 0.05f) {
            text(g, ">", xx + w - 14 - (1f - h) * 6f, yy + (hh - 9) / 2f, 1f,
                    withAlpha(ACC2, (int) (255 * h * e)), false);
        }
    }

    // ---------------------------------------------------------------- icons

    private void drawIcon(DrawContext g, int id, int cx, int cy, int s, float k, int col) {
        MatrixStack m = g.getMatrices();
        m.push();
        m.translate((float) cx, (float) cy, 0f);
        float bob = (float) Math.sin(t * 3f) * k * 1.2f;
        switch (id) {
            case 0 -> {
                m.translate(0f, bob, 0f);
                disc(g, 0, -s * 22 / 100, Math.max(2, s * 20 / 100), col);
                rr(g, -s * 35 / 100, s * 5 / 100, s * 70 / 100, s * 36 / 100, Math.max(2, s * 15 / 100), col);
            }
            case 1 -> {
                int r = Math.max(4, s * 42 / 100);
                ring(g, 0, 0, r, Math.max(1, r - 2), col, 0);
                g.fill(-r, 0, r, 1, col);
                int lat = (int) Math.sqrt((double) r * r - (double) (r / 2) * (r / 2));
                g.fill(-lat, -r / 2, lat, -r / 2 + 1, col);
                g.fill(-lat, r / 2, lat, r / 2 + 1, col);
                int off = (int) (Math.sin(t * 2f) * r * 0.55);
                int hh = (int) Math.sqrt((double) r * r - (double) off * off);
                g.fill(off, -hh, off + 1, hh, col);
            }
            case 2 -> {
                int ro = Math.max(3, s * 30 / 100);
                int ri = Math.max(1, s * 14 / 100);
                ring(g, 0, 0, ro, ri, col, 0);
                m.push();
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t * (20f + 70f * k)));
                int tw = Math.max(1, s * 7 / 100);
                for (int q = 0; q < 8; q++) {
                    m.push();
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(q * 45f));
                    g.fill(-tw, -s * 44 / 100, tw, -s * 26 / 100, col);
                    m.pop();
                }
                m.pop();
            }
            case 3 -> {
                int th = Math.max(2, s * 12 / 100);
                for (int q = -1; q <= 1; q++) {
                    int wq = s * (q == 0 ? 50 : (q < 0 ? 70 : 58)) / 100;
                    int off = (int) (Math.sin(t * 2f + q) * s * 0.06f * (0.3f + k));
                    int x0 = -s * 38 / 100 + off;
                    int y0 = q * s * 28 / 100 - th / 2;
                    g.fill(x0, y0, x0 + wq, y0 + th, col);
                }
            }
            case 4 -> {
                int hw = Math.max(4, s * 42 / 100);
                int top = -s * 32 / 100;
                int bot = s * 20 / 100;
                g.fill(-hw, top, hw, top + 1, col);
                g.fill(-hw, bot - 1, hw, bot, col);
                g.fill(-hw, top, -hw + 1, bot, col);
                g.fill(hw - 1, top, hw, bot, col);
                int mvx = (int) (Math.sin(t * 2.5f) * Math.max(1, hw - 5) * (0.4f + 0.6f * k));
                g.fill(mvx - 2, top + 3, mvx + 2, bot - 3, col);
                int st = Math.max(2, s * 8 / 100);
                g.fill(-s * 12 / 100, bot, s * 12 / 100, bot + st, col);
                g.fill(-s * 26 / 100, bot + st, s * 26 / 100, bot + st + 1, col);
            }
            default -> {
                int ro = Math.max(4, s * 38 / 100);
                ring(g, 0, 0, ro, Math.max(1, ro - 2), col, Math.max(2, ro / 4));
                int mv = (int) (k * 1.5f);
                int bw2 = Math.max(1, s / 16);
                g.fill(-bw2, -ro - 1 + mv, bw2 + 1, -ro / 4 + mv, col);
            }
        }
        m.pop();
    }

    // ---------------------------------------------------------------- panels

    private int rowH() {
        return clamp((height - 120) / 6, 18, 26);
    }

    private int[] panelRect() {
        int w = clamp((int) (width * 0.5f), 280, 400);
        int h = shown == Panel.GRAPHICS ? 46 + 6 * rowH() + 46 : 200;
        h = Math.min(h, height - 10);
        return new int[]{(width - w) / 2, (height - h) / 2, w, h};
    }

    private void drawPanel(DrawContext g, int mx, int my) {
        float e = Math.min(1f, panelAnim);
        int[] r = panelRect();
        int x = r[0], y = r[1], w = r[2], h = r[3];
        g.fill(0, 0, width, height, argb((int) (150 * e), 4, 5, 14));

        MatrixStack m = g.getMatrices();
        m.push();
        float sc = 0.9f + 0.1f * e;
        m.translate(x + w / 2f, y + h / 2f, 0f);
        m.scale(sc, sc, 1f);
        m.translate(-(x + w / 2f), -(y + h / 2f), 0f);

        rr(g, x - 1, y - 1, w + 2, h + 2, 8, withAlpha(ACC1, (int) (90 * e)));
        rr(g, x, y, w, h, 8, argb((int) (238 * e), 14, 16, 32));
        String title = shown == Panel.GRAPHICS ? "Настройки графики" : "Выбор версии игры";
        text(g, title, x + 16, y + 14, 1.5f, withAlpha(0xFFFFFF, (int) (255 * e)), true);
        for (int i = 0; i < w - 32; i += 4) {
            g.fill(x + 16 + i, y + 34, x + 16 + Math.min(i + 4, w - 32), y + 36,
                    withAlpha(lerp(ACC1, ACC2, i / (float) (w - 32)), (int) (200 * e)));
        }

        if (shown == Panel.GRAPHICS) drawGraphics(g, mx, my, x, y, w, h, e);
        else drawVersion(g, mx, my, x, y, w, h, e);
        m.pop();
    }

    private void drawGraphics(DrawContext g, int mx, int my, int x, int y, int w, int h, float e) {
        GameOptions o = MinecraftClient.getInstance().options;
        int rh = rowH();
        String[] names = {"Дальность прорисовки", "Лимит FPS", "Угол обзора (FOV)", "Яркость",
                "Верт. синхронизация", "Полный экран"};
        int fps = o.getMaxFps().getValue();
        String[] vals = {
                o.getViewDistance().getValue() + " чанк.",
                fps >= 260 ? "Без лимита" : String.valueOf(fps),
                o.getFov().getValue() + "°",
                (int) Math.round(o.getGamma().getValue() * 100) + "%"
        };
        tg[0] += ((o.getEnableVsync().getValue() ? 1f : 0f) - tg[0]) * Math.min(1f, dt * 12f);
        tg[1] += ((o.getFullscreen().getValue() ? 1f : 0f) - tg[1]) * Math.min(1f, dt * 12f);
        int a = (int) (255 * e);

        for (int r = 0; r < 6; r++) {
            int ry = y + 44 + r * rh;
            rr(g, x + 12, ry, w - 24, rh - 3, 4, argb((int) (120 * e), 24, 27, 56));
            text(g, names[r], x + 20, ry + (rh - 3 - 9) / 2f, 1f, withAlpha(0xD0D4F0, a), false);
            if (r < 4) {
                miniBtn(g, r * 2, x + w - 120, ry + 2, 22, rh - 7, "-", mx, my, e);
                miniBtn(g, r * 2 + 1, x + w - 38, ry + 2, 22, rh - 7, "+", mx, my, e);
                int vw = textRenderer.getWidth(vals[r]);
                text(g, vals[r], x + w - 98 + (60 - vw) / 2f, ry + (rh - 3 - 9) / 2f, 1f, withAlpha(0xFFFFFF, a), true);
            } else {
                float k = tg[r - 4];
                int sx = x + w - 60;
                int sy = ry + (rh - 3 - 14) / 2;
                rr(g, sx, sy, 40, 14, 7, withAlpha(lerp(0x3A3E60, ACC1, k), a));
                disc(g, sx + 7 + (int) (k * 26), sy + 7, 5, withAlpha(0xFFFFFF, a));
            }
        }
        int bwid = 120;
        miniBtn(g, 12, x + (w - bwid) / 2, y + h - 34, bwid, 24, "Закрыть", mx, my, e);
    }

    private void drawVersion(DrawContext g, int mx, int my, int x, int y, int w, int h, float e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String loader = FabricLoader.getInstance().getModContainer("fabricloader")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
        String[][] info = {
                {"Minecraft", mc.getGameVersion()},
                {"Fabric Loader", loader},
                {"Java", String.valueOf(System.getProperty("java.version"))},
                {"Загружено модов", String.valueOf(FabricLoader.getInstance().getAllMods().size())}
        };
        int a = (int) (255 * e);
        for (int i = 0; i < info.length; i++) {
            int ry = y + 46 + i * 16;
            text(g, info[i][0], x + 20, ry, 1f, withAlpha(0x8F95BE, a), false);
            text(g, info[i][1], x + w - 20 - textRenderer.getWidth(info[i][1]), ry, 1f, withAlpha(0xFFFFFF, a), true);
        }
        List<OrderedText> lines = textRenderer.wrapLines(Text.literal(
                "Версию Minecraft нельзя сменить прямо в игре: выбери другую версию в профиле лаунчера. "
                        + "Этот мод собран под 1.21.4."), w - 40);
        int ny = y + 46 + info.length * 16 + 8;
        for (int i = 0; i < lines.size(); i++) {
            g.drawText(textRenderer, lines.get(i), x + 20, ny + i * 10, withAlpha(0xA0A6D0, Math.max(a, 8)), false);
        }
        int bwid = (w - 48) / 2;
        miniBtn(g, 13, x + 16, y + h - 34, bwid, 24, "Скопировать версию", mx, my, e);
        miniBtn(g, 12, x + w - 16 - bwid, y + h - 34, bwid, 24, "Закрыть", mx, my, e);
    }

    private void miniBtn(DrawContext g, int idx, int x, int y, int w, int h, String label, int mx, int my, float e) {
        boolean over = inside(mx, my, x, y, w, h) && panelAnim > 0.9f;
        hv[idx] += ((over ? 1f : 0f) - hv[idx]) * Math.min(1f, dt * 14f);
        float k = hv[idx];
        rr(g, x, y, w, h, 4, withAlpha(lerp(0x23264A, 0x3A3F7A, k), (int) (255 * e)));
        if (k > 0.02f) rr(g, x, y + h - 2, w, 2, 1, withAlpha(lerp(ACC1, ACC2, k), (int) (200 * k * e)));
        int tw = textRenderer.getWidth(label);
        text(g, label, x + (w - tw) / 2f, y + (h - 9) / 2f, 1f,
                withAlpha(lerp(0xC8CCE8, 0xFFFFFF, k), (int) (255 * e)), true);
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        if (pending != null) return true;
        layout();
        if (panel != Panel.NONE) {
            if (panelAnim > 0.9f) clickPanel(mx, my);
            return true;
        }
        for (int i = 0; i < 6; i++) {
            int y = by + i * (bh + gap);
            if (inside(mx, my, bx, y, bw, bh)) {
                press[i] = 1f;
                runAction(i);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (panel != Panel.NONE) panel = Panel.NONE;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void runAction(int i) {
        MinecraftClient mc = MinecraftClient.getInstance();
        switch (i) {
            case 0 -> go(() -> mc.setScreen(new SelectWorldScreen(this)));
            case 1 -> go(() -> mc.setScreen(new MultiplayerScreen(this)));
            case 2 -> go(() -> mc.setScreen(new OptionsScreen(this, mc.options)));
            case 3 -> openPanel(Panel.VERSION);
            case 4 -> openPanel(Panel.GRAPHICS);
            default -> go(mc::scheduleStop);
        }
    }

    private void go(Runnable r) {
        pending = r;
        pendingMs = System.currentTimeMillis();
    }

    private void openPanel(Panel p) {
        panel = p;
        shown = p;
    }

    private void clickPanel(double mx, double my) {
        int[] r = panelRect();
        int x = r[0], y = r[1], w = r[2], h = r[3];
        if (!inside(mx, my, x, y, w, h)) {
            panel = Panel.NONE;
            return;
        }
        if (shown == Panel.GRAPHICS) {
            int rh = rowH();
            for (int row = 0; row < 6; row++) {
                int ry = y + 44 + row * rh;
                if (row < 4) {
                    if (inside(mx, my, x + w - 120, ry + 2, 22, rh - 7)) adjust(row, -1);
                    else if (inside(mx, my, x + w - 38, ry + 2, 22, rh - 7)) adjust(row, 1);
                } else if (inside(mx, my, x + w - 60, ry, 40, rh - 3)) {
                    adjust(row, 0);
                }
            }
            if (inside(mx, my, x + (w - 120) / 2, y + h - 34, 120, 24)) panel = Panel.NONE;
        } else {
            int bwid = (w - 48) / 2;
            if (inside(mx, my, x + 16, y + h - 34, bwid, 24)) {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.keyboard.setClipboard(mc.getGameVersion());
            } else if (inside(mx, my, x + w - 16 - bwid, y + h - 34, bwid, 24)) {
                panel = Panel.NONE;
            }
        }
    }

    private void adjust(int row, int dir) {
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;
        switch (row) {
            case 0 -> o.getViewDistance().setValue(clamp(o.getViewDistance().getValue() + dir, 2, 32));
            case 1 -> o.getMaxFps().setValue(clamp(o.getMaxFps().getValue() + dir * 10, 10, 260));
            case 2 -> o.getFov().setValue(clamp(o.getFov().getValue() + dir * 5, 30, 110));
            case 3 -> {
                double gm = Math.round((o.getGamma().getValue() + dir * 0.1) * 10.0) / 10.0;
                o.getGamma().setValue(Math.max(0.0, Math.min(1.0, gm)));
            }
            case 4 -> o.getEnableVsync().setValue(!o.getEnableVsync().getValue());
            default -> o.getFullscreen().setValue(!o.getFullscreen().getValue());
        }
        o.write();
    }

    // ---------------------------------------------------------------- helpers

    private void text(DrawContext g, String s, float x, float y, float sc, int color, boolean shadow) {
        if ((color >>> 24) < 8) return;
        MatrixStack m = g.getMatrices();
        m.push();
        m.translate(x, y, 0f);
        m.scale(sc, sc, 1f);
        g.drawText(textRenderer, s, 0, 0, color, shadow);
        m.pop();
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void rr(DrawContext g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    private static void disc(DrawContext g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.sqrt((double) r * r - (double) dy * dy);
            g.fill(cx - dx, cy + dy, cx + dx, cy + dy + 1, color);
        }
    }

    private static void ring(DrawContext g, int cx, int cy, int ro, int ri, int color, int gap) {
        for (int dy = -ro; dy <= ro; dy++) {
            int xo = (int) Math.sqrt((double) ro * ro - (double) dy * dy);
            if (Math.abs(dy) < ri) {
                int xi = (int) Math.sqrt((double) ri * ri - (double) dy * dy);
                seg(g, cx - xo, cx - xi, cy + dy, color, cx, gap, dy);
                seg(g, cx + xi, cx + xo, cy + dy, color, cx, gap, dy);
            } else {
                seg(g, cx - xo, cx + xo, cy + dy, color, cx, gap, dy);
            }
        }
    }

    private static void seg(DrawContext g, int x1, int x2, int y, int color, int cx, int gap, int dy) {
        if (x2 <= x1) return;
        if (gap <= 0 || dy >= 0) {
            g.fill(x1, y, x2, y + 1, color);
            return;
        }
        int gl = cx - gap;
        int gr = cx + gap;
        if (x1 < gl) g.fill(x1, y, Math.min(x2, gl), y + 1, color);
        if (x2 > gr) g.fill(Math.max(x1, gr), y, x2, y + 1, color);
    }

    private static float ease(float x) {
        x = Math.max(0f, Math.min(1f, x));
        float u = 1f - x;
        return 1f - u * u * u;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static int lerp(int a, int b, float k) {
        k = Math.max(0f, Math.min(1f, k));
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * k);
        int gg = (int) (ag + (bg - ag) * k);
        int bl = (int) (ab + (bb - ab) * k);
        return (r << 16) | (gg << 8) | bl;
    }

    private static int withAlpha(int rgb, int a) {
        return (clamp(a, 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static int argb(int a, int r, int g, int b) {
        return (clamp(a, 0, 255) << 24) | (r << 16) | (g << 8) | b;
    }
}
