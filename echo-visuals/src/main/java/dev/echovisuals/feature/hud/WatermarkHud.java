package dev.echovisuals.feature.hud;

import dev.echovisuals.feature.HudFeature;
import dev.echovisuals.setting.BoolSetting;
import dev.echovisuals.util.Draw;
import dev.echovisuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class WatermarkHud extends HudFeature {
    private final BoolSetting showFps = add(new BoolSetting("Show FPS", true));
    private final BoolSetting showPing = add(new BoolSetting("Show ping", true));

    public WatermarkHud() {
        super("Watermark", "Client name with FPS and ping", 6, 6);
    }

    @Override
    protected void draw(DrawContext context, MinecraftClient mc, boolean preview) {
        String brand = "DARKNESS";

        StringBuilder info = new StringBuilder();
        if (showFps.get()) {
            info.append(mc.getCurrentFps()).append(" fps");
        }
        if (showPing.get()) {
            if (info.length() > 0) {
                info.append("  |  ");
            }
            info.append(ping(mc)).append(" ms");
        }
        String rest = info.toString();

        int brandWidth = Draw.width(brand);
        int w = 10 + brandWidth + (rest.isEmpty() ? 0 : 10 + Draw.width(rest));
        int h = 16;

        Draw.panel(context, x, y, w, h);
        Draw.text(context, brand, x + 5, y + 4, Theme.accent());
        if (!rest.isEmpty()) {
            Draw.text(context, rest, x + 5 + brandWidth + 10, y + 4, Draw.TEXT);
        }

        width = w;
        height = h;
    }

    private static int ping(MinecraftClient mc) {
        if (mc.player == null || mc.getNetworkHandler() == null) {
            return 0;
        }
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }
}
