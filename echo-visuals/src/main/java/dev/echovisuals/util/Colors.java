package dev.echovisuals.util;

public final class Colors {
    private Colors() {
    }

    public static int alpha(int argb, int alpha) {
        return ((alpha & 0xFF) << 24) | (argb & 0x00FFFFFF);
    }

    public static int lerp(int from, int to, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * t);
        int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** 0 = red, 0.5 = yellow, 1 = green. */
    public static int health(float fraction) {
        fraction = Math.max(0f, Math.min(1f, fraction));
        if (fraction < 0.5f) {
            return lerp(0xFFE5484D, 0xFFF5C542, fraction * 2f);
        }
        return lerp(0xFFF5C542, 0xFF46D07A, (fraction - 0.5f) * 2f);
    }
}
