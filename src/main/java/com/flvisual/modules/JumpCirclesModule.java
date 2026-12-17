package com.flvisual.modules;

import com.flvisual.settings.ColorSetting;
import com.flvisual.settings.FloatSetting;
import com.flvisual.settings.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public class JumpCirclesModule extends Module {
    public static final class Circle {
        public final double x, y, z;
        public final long start;
        Circle(double x, double y, double z) { this.x = x; this.y = y; this.z = z; this.start = System.currentTimeMillis(); }
    }

    public final ColorSetting color = add(new ColorSetting("Color", 0xFF8A5CFF, true));
    public final ModeSetting colorMode = add(new ModeSetting("Color Mode", "Static", "Static", "Rainbow"));
    public final FloatSetting radius = add(new FloatSetting("Radius", 1.6f, 0.5f, 4f, 0.1f));
    public final FloatSetting duration = add(new FloatSetting("Duration (s)", 1.0f, 0.3f, 3f, 0.1f));
    public final FloatSetting thickness = add(new FloatSetting("Thickness", 0.25f, 0.05f, 0.8f, 0.01f));

    public final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = true;

    public JumpCirclesModule() {
        super("Jump Circles", "Расходящееся кольцо под ногами при прыжке", Category.VISUAL);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) { circles.clear(); return; }
        if (wasOnGround && !p.isOnGround() && p.getVelocity().y > 0.1) {
            circles.add(new Circle(p.getX(), p.getY() + 0.02, p.getZ()));
        }
        wasOnGround = p.isOnGround();
        long life = (long) (duration.f() * 1000);
        long now = System.currentTimeMillis();
        circles.removeIf(c -> now - c.start > life);
    }

    @Override
    protected void onDisable() { circles.clear(); }
}
