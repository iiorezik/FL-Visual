package com.flvisual.modules;

import com.flvisual.settings.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public enum Category {
        VISUAL("Visual"), WORLD("World"), CLIENT("Client");
        public final String title;
        Category(String t) { this.title = t; }
    }

    public final String name;
    public final String description;
    public final Category category;
    public final List<Setting<?>> settings = new ArrayList<>();
    /** Модуль без переключателя (например, Interface). */
    public boolean alwaysOn = false;
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <S extends Setting<?>> S add(S s) { settings.add(s); return s; }

    public boolean isEnabled() { return alwaysOn || enabled; }

    public void setEnabled(boolean v) {
        if (alwaysOn || v == enabled) return;
        enabled = v;
        if (v) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick(MinecraftClient mc) {}
}
