package com.flvisual.cosmetics;

import com.flvisual.modules.ChinaHatModule;
import com.flvisual.modules.ModuleManager;
import com.flvisual.rendering.ColorUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Китайская коническая шляпа. Рисуется в системе координат головы игрока
 * (ModelPart.rotate), поэтому следует за поворотами головы и наклоном при приседании.
 * Конус собран из колец с чередующимся оттенком — «плетёная солома».
 */
public class ChinaHatFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final int SEGMENTS = 40;
    private static final int RINGS = 7;

    public ChinaHatFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        ChinaHatModule m = ModuleManager.get(ChinaHatModule.class);
        if (m == null || !m.isEnabled() || state.invisible) return;

        boolean self = isLocalPlayer(state);
        if (self && !m.self.get()) return;
        if (!self && !m.others.get()) return;

        matrices.push();
        getContextModel().head.rotate(matrices);

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getDebugQuads());
        Matrix4f mat = matrices.peek().getPositionMatrix();

        float s = m.size.f();
        float radius = 0.65f * s;
        float h = 0.40f * s * m.height.f();
        // ось Y в пространстве модели направлена вниз; верх головы = -0.5
        float baseY = -(0.5f - 0.08f + m.offset.f());
        int base = m.color.argb();
        boolean weave = m.weave.get();

        // нижний кант (тёмный ободок)
        for (int j = 0; j < SEGMENTS; j++) {
            double a0 = Math.PI * 2 * j / SEGMENTS, a1 = Math.PI * 2 * (j + 1) / SEGMENTS;
            int col = ColorUtil.shade(base, 0.62f);
            float r0 = radius, r1 = radius * 1.04f;
            quad(vc, mat,
                    (float) Math.cos(a0) * r0, baseY + 0.012f, (float) Math.sin(a0) * r0,
                    (float) Math.cos(a1) * r0, baseY + 0.012f, (float) Math.sin(a1) * r0,
                    (float) Math.cos(a1) * r1, baseY, (float) Math.sin(a1) * r1,
                    (float) Math.cos(a0) * r1, baseY, (float) Math.sin(a0) * r1, col);
        }

        // конус из колец; профиль слегка вогнутый, как у настоящей шляпы
        for (int i = 0; i < RINGS; i++) {
            float t0 = (float) i / RINGS, t1 = (float) (i + 1) / RINGS;
            float r0 = radius * (1 - t0), r1 = radius * (1 - t1);
            float y0 = baseY - h * profile(t0), y1 = baseY - h * profile(t1);
            for (int j = 0; j < SEGMENTS; j++) {
                double a0 = Math.PI * 2 * j / SEGMENTS, a1 = Math.PI * 2 * (j + 1) / SEGMENTS;
                float f = 1.0f;
                if (weave) {
                    f *= (i % 2 == 0) ? 1.0f : 0.86f;
                    f *= (j % 2 == 0) ? 1.0f : 0.93f;
                }
                f *= 0.88f + 0.12f * (float) Math.cos(a0 * 2.0 + 0.8);
                quad(vc, mat,
                        (float) Math.cos(a0) * r0, y0, (float) Math.sin(a0) * r0,
                        (float) Math.cos(a1) * r0, y0, (float) Math.sin(a1) * r0,
                        (float) Math.cos(a1) * r1, y1, (float) Math.sin(a1) * r1,
                        (float) Math.cos(a0) * r1, y1, (float) Math.sin(a0) * r1,
                        ColorUtil.shade(base, f));
            }
        }

        // навершие-шишечка на вершине
        float knobR = 0.05f * s;
        float topY = baseY - h;
        for (int j = 0; j < 10; j++) {
            double a0 = Math.PI * 2 * j / 10, a1 = Math.PI * 2 * (j + 1) / 10;
            int col = ColorUtil.shade(base, 0.7f);
            quad(vc, mat,
                    (float) Math.cos(a0) * knobR, topY, (float) Math.sin(a0) * knobR,
                    (float) Math.cos(a1) * knobR, topY, (float) Math.sin(a1) * knobR,
                    0, topY - knobR * 1.4f, 0, 0, topY - knobR * 1.4f, 0, col);
        }

        matrices.pop();
    }

    private static float profile(float t) {
        return (float) (1.0 - Math.pow(1.0 - t, 1.12));
    }

    private static boolean isLocalPlayer(PlayerEntityRenderState state) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null) return false;
        Vec3d pos = p.getLerpedPos(mc.getRenderTickCounter().getTickDelta(true));
        double dx = pos.x - state.x, dy = pos.y - state.y, dz = pos.z - state.z;
        return dx * dx + dy * dy + dz * dz < 1.0E-4;
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4, int argb) {
        vc.vertex(m, x1, y1, z1).color(argb);
        vc.vertex(m, x2, y2, z2).color(argb);
        vc.vertex(m, x3, y3, z3).color(argb);
        vc.vertex(m, x4, y4, z4).color(argb);
    }
}
