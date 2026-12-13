package dev.echovisuals.feature.hud;

import dev.echovisuals.feature.HudFeature;
import dev.echovisuals.setting.BoolSetting;
import dev.echovisuals.util.Draw;
import dev.echovisuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class CoordsHud extends HudFeature {
    private final BoolSetting showFacing = add(new BoolSetting("Show facing", true));

    public CoordsHud() {
        super("Coordinates", "Your block position and facing", 6, 0);
    }

    @Override
    protected void defaultPosition(int screenWidth, int screenHeight) {
        x = 6;
        y = screenHeight - 22;
    }

    @Override
    protected void draw(DrawContext context, MinecraftClient mc, boolean preview) {
        if (mc.player == null) {
            width = 0;
            height = 0;
            return;
        }

        String label = "XYZ";
        String coords = mc.player.getBlockX() + "  " + mc.player.getBlockY() + "  " + mc.player.getBlockZ();
        if (showFacing.get()) {
            coords += "  " + mc.player.getHorizontalFacing().name().charAt(0);
        }

        int labelWidth = Draw.width(label);
        int w = 10 + labelWidth + 6 + Draw.width(coords);
        int h = 16;
        Draw.panel(context, x, y, w, h);
        Draw.text(context, label, x + 5, y + 4, Theme.accent());
        Draw.text(context, coords, x + 5 + labelWidth + 6, y + 4, Draw.TEXT);
        width = w;
        height = h;
    }
}
