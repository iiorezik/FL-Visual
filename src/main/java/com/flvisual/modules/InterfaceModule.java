package com.flvisual.modules;

import com.flvisual.settings.ColorSetting;
import com.flvisual.settings.FloatSetting;

public class InterfaceModule extends Module {
    public final ColorSetting accent = add(new ColorSetting("Accent Color", 0xFF8A5CFF, false));
    public final FloatSetting dim = add(new FloatSetting("Background Dim", 0.45f, 0f, 0.9f, 0.01f));

    public InterfaceModule() {
        super("Interface", "Цвета и оформление меню FL Visual", Category.CLIENT);
        alwaysOn = true;
    }
}
