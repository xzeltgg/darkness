package dev.echovisuals.feature;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** A feature that draws a movable box on the HUD. */
public abstract class HudFeature extends Feature {
    public int x;
    public int y;
    protected int width;
    protected int height;
    private boolean positioned;

    protected HudFeature(String name, String description, int x, int y) {
        super(name, description, Category.HUD);
        this.x = x;
        this.y = y;
    }

    /** Where the element goes when the player has not moved it yet. */
    protected void defaultPosition(int screenWidth, int screenHeight) {
    }

    /**
     * Draw the element at (x, y) and set width/height to the size that was drawn.
     * When preview is true, show sample data instead of real game data.
     */
    protected abstract void draw(DrawContext context, MinecraftClient mc, boolean preview);

    public final void render(DrawContext context, MinecraftClient mc, boolean preview) {
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        if (!positioned) {
            defaultPosition(sw, sh);
            positioned = true;
        }
        x = Math.max(0, Math.min(x, Math.max(0, sw - width)));
        y = Math.max(0, Math.min(y, Math.max(0, sh - height)));
        draw(context, mc, preview);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public boolean contains(double mx, double my) {
        return mx >= x - 2 && mx < x + width + 2 && my >= y - 2 && my < y + height + 2;
    }

    @Override
    public void writeExtra(JsonObject object) {
        object.addProperty("x", x);
        object.addProperty("y", y);
    }

    @Override
    public void readExtra(JsonObject object) {
        if (object.has("x") && object.has("y")) {
            x = object.get("x").getAsInt();
            y = object.get("y").getAsInt();
            positioned = true;
        }
    }
}
