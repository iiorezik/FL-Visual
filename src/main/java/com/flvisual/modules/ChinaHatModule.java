package com.flvisual.modules;

import com.flvisual.settings.BoolSetting;
import com.flvisual.settings.ColorSetting;
import com.flvisual.settings.FloatSetting;

public class ChinaHatModule extends Module {
    public final ColorSetting color = add(new ColorSetting("Color", 0xFFD9B66A, true));
    public final FloatSetting size = add(new FloatSetting("Size", 1.0f, 0.5f, 2.0f, 0.05f));
    public final FloatSetting height = add(new FloatSetting("Cone Height", 1.0f, 0.4f, 2.0f, 0.05f));
    public final FloatSetting offset = add(new FloatSetting("Vertical Offset", 0.0f, -0.3f, 0.5f, 0.01f));
    public final BoolSetting weave = add(new BoolSetting("Straw Weave", true));
    public final BoolSetting self = add(new BoolSetting("Show On Self", true));
    public final BoolSetting others = add(new BoolSetting("Show On Others", true));

    public ChinaHatModule() {
        super("China Hat", "Китайская коническая соломенная шляпа на голове", Category.VISUAL);
    }
}
