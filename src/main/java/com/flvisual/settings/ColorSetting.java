package com.flvisual.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Цвет в формате ARGB. hasAlpha = можно ли настраивать прозрачность. */
public class ColorSetting extends Setting<Integer> {
    public final boolean hasAlpha;

    public ColorSetting(String name, int argb, boolean hasAlpha) {
        super(name, argb);
        this.hasAlpha = hasAlpha;
    }

    @Override
    public void set(Integer v) {
        value = hasAlpha ? v : (v | 0xFF000000);
    }

    public int argb() { return value; }
    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { set(e.getAsInt()); }
}
