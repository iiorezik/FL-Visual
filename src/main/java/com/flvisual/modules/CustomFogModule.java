package com.flvisual.modules;

import com.flvisual.settings.ColorSetting;

public class CustomFogModule extends Module {
    public final ColorSetting color = add(new ColorSetting("Fog Color", 0xFFB070FF, false));

    public CustomFogModule() {
        super("Custom Fog", "Свой цвет тумана", Category.WORLD);
    }
}
