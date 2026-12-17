package com.flvisual.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting<String> {
    public final String[] modes;

    public ModeSetting(String name, String def, String... modes) {
        super(name, def);
        this.modes = modes;
    }

    public void cycle() {
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(value)) { value = modes[(i + 1) % modes.length]; return; }
        }
        value = modes[0];
    }

    public boolean is(String m) { return value.equals(m); }
    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) {
        String s = e.getAsString();
        for (String m : modes) if (m.equals(s)) { value = s; return; }
    }
}
