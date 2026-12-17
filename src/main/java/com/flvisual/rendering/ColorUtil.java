package com.flvisual.rendering;

public final class ColorUtil {
    private ColorUtil() {}

    public static int argb(int a, int r, int g, int b) {
        return (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | (b & 255);
    }
    public static int a(int c) { return c >>> 24; }
    public static int r(int c) { return c >> 16 & 255; }
    public static int g(int c) { return c >> 8 & 255; }
    public static int b(int c) { return c & 255; }
    public static int withAlpha(int c, int a) { return (a & 255) << 24 | (c & 0xFFFFFF); }
    public static int mulAlpha(int c, float f) { return withAlpha(c, Math.round(a(c) * Math.max(0f, Math.min(1f, f)))); }

    public static int shade(int c, float f) {
        return argb(a(c), clamp(r(c) * f), clamp(g(c) * f), clamp(b(c) * f));
    }
    private static int clamp(float v) { return Math.max(0, Math.min(255, Math.round(v))); }

    /** @return {h, s, v} в диапазоне 0..1 */
    public static float[] rgbToHsv(int c) {
        float r = r(c) / 255f, g = g(c) / 255f, b = b(c) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float d = max - min, h;
        if (d == 0) h = 0;
        else if (max == r) h = ((g - b) / d % 6f) / 6f;
        else if (max == g) h = ((b - r) / d + 2f) / 6f;
        else h = ((r - g) / d + 4f) / 6f;
        if (h < 0) h += 1f;
        return new float[]{h, max == 0 ? 0 : d / max, max};
    }

    public static int hsvToRgb(float h, float s, float v, int alpha) {
        h = h - (float) Math.floor(h);
        float hh = h * 6f;
        int i = (int) Math.floor(hh) % 6;
        float f = hh - (float) Math.floor(hh);
        float p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        float r, g, b;
        switch (i) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return argb(alpha, clamp(r * 255), clamp(g * 255), clamp(b * 255));
    }

    public static int hueShift(int c, float degrees) {
        float[] hsv = rgbToHsv(c);
        return hsvToRgb(hsv[0] + degrees / 360f, hsv[1], hsv[2], a(c));
    }

    public static int rainbow(float speed, float s, float v) {
        float h = (System.currentTimeMillis() % 100000L) / 1000f * speed * 0.1f;
        return hsvToRgb(h, s, v, 255);
    }
}
