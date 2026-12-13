package dev.echovisuals.gui;

import dev.echovisuals.config.ConfigManager;
import dev.echovisuals.feature.Features;
import dev.echovisuals.feature.HudFeature;
import dev.echovisuals.util.Draw;
import dev.echovisuals.util.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/** Drag the enabled HUD elements to where you want them. Esc goes back to the menu. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudFeature dragged;
    private int offsetX;
    private int offsetY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD editor"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x66000000);

        boolean any = false;
        for (HudFeature hud : Features.huds()) {
            if (!hud.isEnabled()) {
                continue;
            }
            any = true;
            hud.render(context, client, true);

            boolean active = hud == dragged || (dragged == null && hud.contains(mouseX, mouseY));
            Draw.outline(context, hud.x - 2, hud.y - 2, hud.width() + 4, hud.height() + 4,
                    active ? Theme.accent() : 0x66FFFFFF);
        }

        String hint = any
                ? "Drag the elements   |   Esc - back to the menu"
                : "No HUD elements are enabled. Turn some on in the menu (HUD tab).";
        Draw.centeredText(context, hint, 0, 8, width, Draw.TEXT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            List<HudFeature> huds = Features.huds();
            for (int i = huds.size() - 1; i >= 0; i--) {
                HudFeature hud = huds.get(i);
                if (hud.isEnabled() && hud.contains(mouseX, mouseY)) {
                    dragged = hud;
                    offsetX = (int) mouseX - hud.x;
                    offsetY = (int) mouseY - hud.y;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragged != null) {
            dragged.x = Math.max(0, Math.min((int) mouseX - offsetX, Math.max(0, width - dragged.width())));
            dragged.y = Math.max(0, Math.min((int) mouseY - offsetY, Math.max(0, height - dragged.height())));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragged != null) {
            dragged = null;
            ConfigManager.save();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        ConfigManager.save();
        client.setScreen(parent);
    }
}
