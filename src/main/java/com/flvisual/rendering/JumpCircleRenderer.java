package com.flvisual.rendering;

import com.flvisual.modules.JumpCirclesModule;
import com.flvisual.modules.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class JumpCircleRenderer {
    private static final int SEGMENTS = 48;

    private JumpCircleRenderer() {}

    public static void init() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(JumpCircleRenderer::render);
    }

    private static void render(WorldRenderContext ctx) {
        JumpCirclesModule m = ModuleManager.get(JumpCirclesModule.class);
        if (m == null || !m.isEnabled() || m.circles.isEmpty()) return;
        MatrixStack matrices = ctx.matrixStack();
        VertexConsumerProvider consumers = ctx.consumers();
        if (matrices == null || consumers == null) return;

        Vec3d cam = ctx.camera().getPos();
        VertexConsumer vc = consumers.getBuffer(RenderLayer.getDebugQuads());
        long now = System.currentTimeMillis();
        float life = m.duration.f() * 1000f;

        matrices.push();
        Matrix4f mat = matrices.peek().getPositionMatrix();
        for (JumpCirclesModule.Circle c : m.circles) {
            float t = Math.min(1f, (now - c.start) / life);
            float eased = 1f - (1f - t) * (1f - t);
            float outer = 0.2f + m.radius.f() * eased;
            float inner = Math.max(0f, outer - m.thickness.f());
            int col = m.colorMode.is("Rainbow") ? ColorUtil.rainbow(1.5f, 0.8f, 1f) : m.color.argb();
            col = ColorUtil.mulAlpha(col, 1f - t);
            float cx = (float) (c.x - cam.x), cy = (float) (c.y - cam.y), cz = (float) (c.z - cam.z);
            for (int j = 0; j < SEGMENTS; j++) {
                double a0 = Math.PI * 2 * j / SEGMENTS, a1 = Math.PI * 2 * (j + 1) / SEGMENTS;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                vc.vertex(mat, cx + c0 * inner, cy, cz + s0 * inner).color(ColorUtil.mulAlpha(col, 0.25f));
                vc.vertex(mat, cx + c1 * inner, cy, cz + s1 * inner).color(ColorUtil.mulAlpha(col, 0.25f));
                vc.vertex(mat, cx + c1 * outer, cy, cz + s1 * outer).color(col);
                vc.vertex(mat, cx + c0 * outer, cy, cz + s0 * outer).color(col);
            }
        }
        matrices.pop();

        if (consumers instanceof VertexConsumerProvider.Immediate imm) imm.draw(RenderLayer.getDebugQuads());
    }
}
