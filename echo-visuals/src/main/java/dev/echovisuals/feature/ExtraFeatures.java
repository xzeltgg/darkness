package dev.echovisuals.feature;

import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.util.Draw;
import dev.echovisuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ExtraFeatures {
    private static final long START = System.currentTimeMillis();

    private ExtraFeatures() {
    }

    public static Feature[] create() {
        return new Feature[]{
                new FpsHud(), new PingHud(), new CpsHud(), new SpeedHud(), new ClockHud(),
                new ItemCounterHud(), new ComboHud(), new MemoryHud(), new ServerHud(),
                new KeystrokesHud(), new ModuleList(), new Fullbright()
        };
    }

    // ------------------------------------------------------------ base

    public abstract static class SimpleHud extends HudFeature {
        private final int dx;
        private final int dy;

        protected SimpleHud(String name, String desc, int dx, int dy) {
            super(name, desc, dx, dy);
            this.dx = dx;
            this.dy = dy;
        }

        @Override
        protected void defaultPosition(int sw, int sh) {
            this.x = dx;
            this.y = dy;
        }

        protected abstract String line(MinecraftClient mc);

        @Override
        protected void draw(DrawContext g, MinecraftClient mc, boolean editing) {
            String s = line(mc);
            if (s == null) {
                if (!editing) {
                    width = 0;
                    height = 0;
                    return;
                }
                s = name;
            }
            int w = Draw.width(s) + 10;
            Draw.panel(g, x, y, w, 16);
            Draw.text(g, s, x + 5, y + 4, Draw.TEXT);
            width = w;
            height = 16;
        }
    }

    // ------------------------------------------------------------ HUD

    public static final class FpsHud extends SimpleHud {
        public FpsHud() {
            super("FPS", "Shows your frames per second", 6, 40);
        }

        @Override
        protected String line(MinecraftClient mc) {
            return mc.getCurrentFps() + " FPS";
        }
    }

    public static final class PingHud extends SimpleHud {
        public PingHud() {
            super("Ping", "Shows your latency to the server", 6, 58);
        }

        @Override
        protected String line(MinecraftClient mc) {
            if (mc.player == null || mc.getNetworkHandler() == null) return null;
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return e == null ? "Ping: --" : "Ping: " + e.getLatency() + " ms";
        }
    }

    public static final class CpsHud extends SimpleHud {
        private final ArrayDeque<Long> left = new ArrayDeque<>();
        private final ArrayDeque<Long> right = new ArrayDeque<>();
        private boolean lastL;
        private boolean lastR;

        public CpsHud() {
            super("CPS", "Clicks per second (left | right)", 6, 76);
        }

        @Override
        protected String line(MinecraftClient mc) {
            long now = System.currentTimeMillis();
            long win = mc.getWindow().getHandle();
            boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
            if (mc.currentScreen == null) {
                if (l && !lastL) left.add(now);
                if (r && !lastR) right.add(now);
            }
            lastL = l;
            lastR = r;
            while (!left.isEmpty() && now - left.peekFirst() > 1000) left.pollFirst();
            while (!right.isEmpty() && now - right.peekFirst() > 1000) right.pollFirst();
            return "CPS: " + left.size() + " | " + right.size();
        }
    }

    public static final class SpeedHud extends SimpleHud {
        public SpeedHud() {
            super("Speed", "Your horizontal speed in blocks per second", 6, 94);
        }

        @Override
        protected String line(MinecraftClient mc) {
            if (mc.player == null) return null;
            var v = mc.player.getVelocity();
            double s = Math.hypot(v.x, v.z) * 20.0;
            return String.format(Locale.ROOT, "%.1f b/s", s);
        }
    }

    public static final class ClockHud extends SimpleHud {
        private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");

        public ClockHud() {
            super("Clock", "Real time and how long you have been playing", 6, 112);
        }

        @Override
        protected String line(MinecraftClient mc) {
            long min = (System.currentTimeMillis() - START) / 60000L;
            return LocalTime.now().format(FMT) + " | " + min + " min";
        }
    }

    public static final class ItemCounterHud extends SimpleHud {
        private final ModeSetting item = (ModeSetting) add(new ModeSetting("Item", "Totem",
                new String[]{"Totem", "Golden apple", "Ender pearl", "Arrow"}));

        public ItemCounterHud() {
            super("Item Counter", "Counts a chosen item in your inventory", 6, 130);
        }

        @Override
        protected String line(MinecraftClient mc) {
            if (mc.player == null) return null;
            Item it;
            if (item.is("Totem")) it = Items.TOTEM_OF_UNDYING;
            else if (item.is("Golden apple")) it = Items.GOLDEN_APPLE;
            else if (item.is("Ender pearl")) it = Items.ENDER_PEARL;
            else it = Items.ARROW;
            var inv = mc.player.getInventory();
            int n = 0;
            for (int i = 0; i < inv.size(); i++) {
                ItemStack st = inv.getStack(i);
                if (st.isOf(it)) n += st.getCount();
            }
            return item.get() + ": " + n;
        }
    }

    public static final class ComboHud extends SimpleHud implements AttackListener {
        private int combo;
        private long last;

        public ComboHud() {
            super("Combo", "Counts your attacks in a row", 6, 148);
        }

        @Override
        public void onAttack(MinecraftClient mc, Entity target) {
            long now = System.currentTimeMillis();
            if (now - last > 2000) combo = 0;
            combo++;
            last = now;
        }

        @Override
        protected String line(MinecraftClient mc) {
            if (System.currentTimeMillis() - last > 2000) combo = 0;
            return "Combo: " + combo;
        }
    }

    public static final class MemoryHud extends SimpleHud {
        public MemoryHud() {
            super("Memory", "Java memory used by the game", 6, 166);
        }

        @Override
        protected String line(MinecraftClient mc) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
            long max = rt.maxMemory() / 1048576L;
            return "RAM: " + used + "/" + max + " MB";
        }
    }

    public static final class ServerHud extends SimpleHud {
        public ServerHud() {
            super("Server", "Address of the server you are on", 6, 184);
        }

        @Override
        protected String line(MinecraftClient mc) {
            ServerInfo s = mc.getCurrentServerEntry();
            return s == null ? "Singleplayer" : s.address;
        }
    }

    public static final class KeystrokesHud extends HudFeature {
        public KeystrokesHud() {
            super("Keystrokes", "Shows pressed movement and mouse keys", 0, 0);
        }

        @Override
        protected void defaultPosition(int sw, int sh) {
            this.x = sw - 80;
            this.y = Math.max(6, sh - 70);
        }

        private void key(DrawContext g, String s, int kx, int ky, int kw, boolean down) {
            int bg = down ? ((Theme.accent() & 0xFFFFFF) | 0xB0000000) : 0x90000000;
            g.fill(kx, ky, kx + kw, ky + 18, bg);
            Draw.text(g, s, kx + (kw - Draw.width(s)) / 2, ky + 5, down ? 0xFFFFFFFF : Draw.TEXT);
        }

        @Override
        protected void draw(DrawContext g, MinecraftClient mc, boolean editing) {
            var o = mc.options;
            key(g, "W", x + 24, y, 22, o.forwardKey.isPressed());
            key(g, "A", x, y + 20, 22, o.leftKey.isPressed());
            key(g, "S", x + 24, y + 20, 22, o.backKey.isPressed());
            key(g, "D", x + 48, y + 20, 22, o.rightKey.isPressed());
            key(g, "LMB", x, y + 40, 22, o.attackKey.isPressed());
            key(g, "SPC", x + 24, y + 40, 22, o.jumpKey.isPressed());
            key(g, "RMB", x + 48, y + 40, 22, o.useKey.isPressed());
            width = 70;
            height = 58;
        }
    }

    public static final class ModuleList extends HudFeature {
        public ModuleList() {
            super("Module List", "Lists the modules you have enabled", 0, 6);
        }

        @Override
        protected void defaultPosition(int sw, int sh) {
            this.x = sw - 110;
            this.y = 6;
        }

        @Override
        protected void draw(DrawContext g, MinecraftClient mc, boolean editing) {
            List<String> names = new ArrayList<>();
            for (Feature f : Features.all()) {
                if (f.isEnabled() && !(f instanceof HudFeature)) names.add(f.name);
            }
            if (names.isEmpty()) {
                if (!editing) {
                    width = 0;
                    height = 0;
                    return;
                }
                names.add(name);
            }
            names.sort((a, b) -> Draw.width(b) - Draw.width(a));
            int w = 10 + Draw.width(names.get(0));
            int h = 6 + names.size() * 11;
            Draw.panel(g, x, y, w, h);
            for (int i = 0; i < names.size(); i++) {
                String n = names.get(i);
                Draw.text(g, n, x + w - 5 - Draw.width(n), y + 4 + i * 11, Theme.accent());
            }
            width = w;
            height = h;
        }
    }

    // ------------------------------------------------------------ visuals

    public static final class Fullbright extends Feature {
        private boolean applied;

        public Fullbright() {
            super("Fullbright", "Makes dark places bright (night vision look)", Category.VISUALS);
        }

        @Override
        public void tick(MinecraftClient mc) {
            if (mc.player == null) return;
            StatusEffectInstance cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < 300) {
                mc.player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 600, 0, false, false, false));
                applied = true;
            }
        }

        @Override
        protected void onDisable() {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (applied && mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            applied = false;
        }
    }
}
