package com.flvisual.modules;

import com.flvisual.settings.FloatSetting;
import net.minecraft.client.MinecraftClient;

public class WorldTimeModule extends Module {
    public final FloatSetting hours = add(new FloatSetting("Time (hours)", 12f, 0f, 24f, 0.25f));

    public WorldTimeModule() {
        super("World Time", "Фиксирует клиентское время суток", Category.WORLD);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.world == null) return;
        // 0 тиков = 06:00
        long ticks = Math.floorMod((long) ((hours.f() - 6f) * 1000f), 24000L);
        mc.world.getLevelProperties().setTimeOfDay(ticks);
    }
}
