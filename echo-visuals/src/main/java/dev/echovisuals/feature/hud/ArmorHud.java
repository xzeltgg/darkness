package dev.echovisuals.feature.hud;

import dev.echovisuals.feature.HudFeature;
import dev.echovisuals.setting.BoolSetting;
import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.util.Colors;
import dev.echovisuals.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ArmorHud extends HudFeature {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private final ModeSetting layout = add(new ModeSetting("Layout", "Vertical", "Vertical", "Horizontal"));
    private final BoolSetting showDurability = add(new BoolSetting("Durability %", true));

    public ArmorHud() {
        super("Armor HUD", "Worn armor with its durability", 0, 0);
    }

    @Override
    protected void defaultPosition(int screenWidth, int screenHeight) {
        x = screenWidth - 64;
        y = screenHeight / 2 - 40;
    }

    @Override
    protected void draw(DrawContext context, MinecraftClient mc, boolean preview) {
        List<ItemStack> stacks = new ArrayList<>();
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = preview ? sample(slot) : mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }
        if (stacks.isEmpty()) {
            width = 0;
            height = 0;
            return;
        }

        int n = stacks.size();
        String[] labels = new String[n];
        int[] colors = new int[n];
        int maxLabel = 0;
        for (int i = 0; i < n; i++) {
            ItemStack stack = stacks.get(i);
            if (showDurability.get() && stack.isDamageable()) {
                int max = stack.getMaxDamage();
                int percent = Math.max(0, Math.round(100f * (max - stack.getDamage()) / max));
                labels[i] = percent + "%";
                colors[i] = Colors.health(percent / 100f);
                maxLabel = Math.max(maxLabel, Draw.width(labels[i]));
            }
        }

        if (layout.is("Vertical")) {
            int w = 8 + 16 + (maxLabel > 0 ? 5 + maxLabel : 0);
            int h = 4 + n * 18;
            Draw.panel(context, x, y, w, h);
            for (int i = 0; i < n; i++) {
                int iy = y + 3 + i * 18;
                context.drawItem(stacks.get(i), x + 4, iy);
                if (labels[i] != null) {
                    Draw.text(context, labels[i], x + 4 + 16 + 5, iy + 4, colors[i]);
                }
            }
            width = w;
            height = h;
        } else {
            int colWidth = Math.max(16, maxLabel) + 4;
            int w = n * colWidth + 4;
            int h = maxLabel > 0 ? 34 : 24;
            Draw.panel(context, x, y, w, h);
            for (int i = 0; i < n; i++) {
                int cx = x + 2 + i * colWidth;
                context.drawItem(stacks.get(i), cx + (colWidth - 16) / 2, y + 4);
                if (labels[i] != null) {
                    int lw = Draw.width(labels[i]);
                    Draw.text(context, labels[i], cx + (colWidth - lw) / 2, y + 22, colors[i]);
                }
            }
            width = w;
            height = h;
        }
    }

    private static ItemStack sample(EquipmentSlot slot) {
        ItemStack stack = switch (slot) {
            case HEAD -> new ItemStack(Items.DIAMOND_HELMET);
            case CHEST -> new ItemStack(Items.DIAMOND_CHESTPLATE);
            case LEGS -> new ItemStack(Items.DIAMOND_LEGGINGS);
            default -> new ItemStack(Items.DIAMOND_BOOTS);
        };
        stack.setDamage(stack.getMaxDamage() / 4);
        return stack;
    }
}
