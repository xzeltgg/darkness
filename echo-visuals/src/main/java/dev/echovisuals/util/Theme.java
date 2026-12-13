package dev.echovisuals.util;

/** The accent colour shared by the menu and the HUD. */
public final class Theme {
    private static final int[] PRESETS = {
            0xFF8B6CFF, // violet
            0xFF2ECDF2, // cyan
            0xFFFF5C8A, // pink
            0xFF4ADE80, // green
            0xFFFFB020  // amber
    };

    private static int index = 0;

    private Theme() {
    }

    public static int accent() {
        return PRESETS[index];
    }

    public static int accentDim() {
        return Colors.alpha(accent(), 0x40);
    }

    public static void next() {
        index = (index + 1) % PRESETS.length;
    }

    public static int getIndex() {
        return index;
    }

    public static void setIndex(int value) {
        index = Math.floorMod(value, PRESETS.length);
    }
}
