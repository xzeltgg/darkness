package dev.echovisuals.feature;

import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.setting.NumberSetting;
import dev.echovisuals.util.Draw;
import dev.echovisuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class ProFeatures {
    private ProFeatures() {
    }

    public static Feature[] create() {
        return new Feature[]{
                new HungerHud(), new SaturationHud(), new ArmorNotifier(), new DynamicIsland(),
                new HitBubble(), new KillEffects(), new AutoRespawn(), new RainbowTheme()
        };
    }

    private static ParticleEffect particle(String mode) {
        return switch (mode) {
            case "Crit" -> ParticleTypes.CRIT;
            case "Cloud" -> ParticleTypes.CLOUD;
            case "Fireworks" -> ParticleTypes.FIREWORK;
            case "Soul fire" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "Snow" -> ParticleTypes.SNOWFLAKE;
            case "Totem" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "Soul" -> ParticleTypes.SOUL;
            case "Hearts" -> ParticleTypes.HEART;
            case "Flames" -> ParticleTypes.FLAME;
            default -> ParticleTypes.END_ROD;
        };
    }

    // ------------------------------------------------------------ HUD

    public static final class HungerHud extends ExtraFeatures.SimpleHud {
        public HungerHud() {
            super("Hunger", "Your food level", 6, 330);
        }

        @Override
        protected String line(MinecraftClient mc) {
            if (mc.player == null) return null;
            return "Hunger: " + mc.player.getHungerManager().getFoodLevel() + "/20";
        }
    }

    public static final class SaturationHud extends ExtraFeatures.SimpleHud {
        public SaturationHud() {
            super("Saturation", "Your hidden saturation level", 6, 348);
        }

        @Override
        protected String line(MinecraftClient mc) {
            if (mc.player == null) return null;
            return String.format(Locale.ROOT, "Saturation: %.1f", mc.player.getHungerManager().getSaturationLevel());
        }
    }

    public static final class ArmorNotifier extends ExtraFeatures.SimpleHud {
        private final NumberSetting threshold = (NumberSetting) add(new NumberSetting("Warn below %", 20, 5, 80, 5));

        public ArmorNotifier() {
            super("Armor Notifier", "Warns you when an armor piece is almost broken", 6, 366);
        }

        @Override
        protected String line(MinecraftClient mc) {
            if (mc.player == null) return null;
            int worst = 101;
            String nm = "";
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot s : slots) {
                ItemStack st = mc.player.getEquippedStack(s);
                if (!st.isDamageable()) continue;
                int max = st.getMaxDamage();
                int pct = (max - st.getDamage()) * 100 / max;
                if (pct < worst) {
                    worst = pct;
                    nm = st.getName().getString();
                }
            }
            if (worst < threshold.get()) return nm + " " + worst + "%";
            return null;
        }
    }

    public static final class DynamicIsland extends HudFeature {
        private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");
        private float cur = 70f;

        public DynamicIsland() {
            super("Dynamic Island", "Animated pill with live info (FPS, ping, time)", 0, 6);
        }

        @Override
        protected void defaultPosition(int sw, int sh) {
            this.x = (sw - 110) / 2;
            this.y = 6;
        }

        @Override
        protected void draw(DrawContext g, MinecraftClient mc, boolean editing) {
            int phase = (int) ((System.currentTimeMillis() / 3000L) % 3L);
            String s;
            if (phase == 0) {
                s = mc.getCurrentFps() + " FPS";
            } else if (phase == 1) {
                String p = "--";
                if (mc.player != null && mc.getNetworkHandler() != null) {
                    PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    if (e != null) p = e.getLatency() + " ms";
                }
                s = "Ping " + p;
            } else {
                s = LocalTime.now().format(FMT);
            }
            float target = Draw.width(s) + 26;
            cur += (target - cur) * 0.15f;
            int w = (int) cur;
            Draw.panel(g, x, y, w, 18);
            g.fill(x + 6, y + 7, x + 10, y + 11, Theme.accent());
            Draw.text(g, s, x + 16, y + 5, Draw.TEXT);
            width = w;
            height = 18;
        }
    }

    // ------------------------------------------------------------ visuals

    public static final class HitBubble extends Feature implements AttackListener {
        private final ModeSetting mode = (ModeSetting) add(new ModeSetting("Particle", "End rod",
                new String[]{"End rod", "Crit", "Cloud", "Fireworks", "Soul fire", "Snow"}));
        private final NumberSetting size = (NumberSetting) add(new NumberSetting("Size", 1.0, 0.5, 3.0, 0.5));
        private final NumberSetting amount = (NumberSetting) add(new NumberSetting("Amount", 24, 8, 60, 4));

        public HitBubble() {
            super("Hit Bubble", "Ring of particles around the target when you hit", Category.VISUALS);
        }

        @Override
        public void onAttack(MinecraftClient mc, Entity target) {
            if (mc.world == null) return;
            ParticleEffect p = particle(mode.get());
            double cx = target.getX();
            double cy = target.getY() + target.getHeight() * 0.5;
            double cz = target.getZ();
            int n = amount.i();
            double sp = 0.12 * size.get();
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * i / n;
                double c = Math.cos(a);
                double s = Math.sin(a);
                mc.world.addParticle(p, cx + c * 0.3, cy, cz + s * 0.3, c * sp, 0.0, s * sp);
            }
        }
    }

    public static final class KillEffects extends Feature implements AttackListener {
        private final ModeSetting mode = (ModeSetting) add(new ModeSetting("Effect", "Totem",
                new String[]{"Totem", "Soul", "Fireworks", "Hearts", "Flames"}));
        private final NumberSetting amount = (NumberSetting) add(new NumberSetting("Amount", 40, 10, 100, 10));
        private Entity tracked;
        private long time;

        public KillEffects() {
            super("Kill Effects", "Particle burst when the target you hit dies", Category.VISUALS);
        }

        @Override
        public void onAttack(MinecraftClient mc, Entity target) {
            tracked = target;
            time = System.currentTimeMillis();
        }

        @Override
        public void tick(MinecraftClient mc) {
            if (tracked == null || mc.world == null) return;
            if (System.currentTimeMillis() - time > 5000L) {
                tracked = null;
                return;
            }
            if (tracked instanceof LivingEntity le && (le.isDead() || le.getHealth() <= 0f)) {
                ParticleEffect p = particle(mode.get());
                ThreadLocalRandom r = ThreadLocalRandom.current();
                double cx = tracked.getX();
                double cy = tracked.getY() + tracked.getHeight() * 0.5;
                double cz = tracked.getZ();
                int n = amount.i();
                for (int i = 0; i < n; i++) {
                    mc.world.addParticle(p, cx, cy, cz,
                            (r.nextDouble() - 0.5) * 0.5,
                            r.nextDouble() * 0.4,
                            (r.nextDouble() - 0.5) * 0.5);
                }
                tracked = null;
            }
        }
    }

    public static final class AutoRespawn extends Feature {
        private final NumberSetting delay = (NumberSetting) add(new NumberSetting("Delay (ticks)", 10, 0, 40, 2));
        private int wait;

        public AutoRespawn() {
            super("Auto Respawn", "Respawns you automatically after you die", Category.VISUALS);
        }

        @Override
        public void tick(MinecraftClient mc) {
            if (mc.player == null) return;
            if (mc.player.isDead()) {
                wait++;
                if (wait > delay.i()) {
                    mc.player.requestRespawn();
                    wait = 0;
                }
            } else {
                wait = 0;
            }
        }
    }

    public static final class RainbowTheme extends Feature {
        private final NumberSetting speed = (NumberSetting) add(new NumberSetting("Speed (ticks)", 20, 2, 60, 2));
        private int ticks;
        private int startIndex;

        public RainbowTheme() {
            super("Rainbow Effects", "Cycles the interface colors automatically", Category.VISUALS);
        }

        @Override
        protected void onEnable() {
            startIndex = Theme.getIndex();
            ticks = 0;
        }

        @Override
        protected void onDisable() {
            Theme.setIndex(startIndex);
        }

        @Override
        public void tick(MinecraftClient mc) {
            ticks++;
            if (ticks >= speed.i()) {
                ticks = 0;
                Theme.next();
            }
        }
    }
}
