package com.flvisual.modules;

import com.flvisual.rendering.ColorUtil;
import com.flvisual.settings.BoolSetting;
import com.flvisual.settings.ColorSetting;
import com.flvisual.settings.FloatSetting;
import com.flvisual.settings.ModeSetting;

public class SkyColorModule extends Module {
    public final ColorSetting color = add(new ColorSetting("Sky Color", 0xFF9B4DFF, false));
    public final ModeSetting mode = add(new ModeSetting("Mode", "Static", "Static", "Rainbow", "Pulse"));
    public final FloatSetting hueShift = add(new FloatSetting("Hue Shift", 0f, -180f, 180f, 1f));
    public final FloatSetting speed = add(new FloatSetting("Animation Speed", 1.0f, 0.1f, 5f, 0.1f));
    public final BoolSetting dayNight = add(new BoolSetting("Keep Day/Night Cycle", false));
    public final BoolSetting matchFog = add(new BoolSetting("Match Fog (horizon)", true));
    public final BoolSetting nether = add(new BoolSetting("Apply In Nether", true));
    public final BoolSetting end = add(new BoolSetting("Apply In End", true));
    public final BoolSetting clouds = add(new BoolSetting("Custom Clouds", false));
    public final ColorSetting cloudColor = add(new ColorSetting("Cloud Color", 0xFFFFC2F0, false));

    public SkyColorModule() {
        super("Sky Color", "Изменение цвета неба, облаков и горизонта", Category.WORLD);
    }

    /** Итоговый RGB неба с учётом режима и сдвига оттенка. */
    public int resolved() { return resolve(color.argb()); }

    public int resolveClouds() { return resolve(cloudColor.argb()); }

    private int resolve(int base) {
        int c = base;
        if (mode.is("Rainbow")) {
            float[] hsv = ColorUtil.rgbToHsv(base);
            c = ColorUtil.rainbow(speed.f(), Math.max(0.35f, hsv[1]), Math.max(0.5f, hsv[2]));
        } else if (mode.is("Pulse")) {
            float k = 0.65f + 0.35f * (float) Math.sin(System.currentTimeMillis() / 1000.0 * speed.f() * 2.0);
            c = ColorUtil.shade(base, k);
        }
        if (hueShift.f() != 0f) c = ColorUtil.hueShift(c, hueShift.f());
        return c;
    }
}
