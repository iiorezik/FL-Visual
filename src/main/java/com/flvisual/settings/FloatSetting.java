package com.flvisual.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class FloatSetting extends Setting<Float> {
    public final float min, max, step;

    public FloatSetting(String name, float def, float min, float max, float step) {
        super(name, def);
        this.min = min; this.max = max; this.step = step;
    }

    @Override
    public void set(Float v) {
        float x = Math.max(min, Math.min(max, v));
        if (step > 0) x = Math.round(x / step) * step;
        value = Math.max(min, Math.min(max, x));
    }

    public float f() { return value; }
    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { set(e.getAsFloat()); }
}
