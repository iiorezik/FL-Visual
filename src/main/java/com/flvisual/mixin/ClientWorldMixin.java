package com.flvisual.mixin;

import com.flvisual.modules.ModuleManager;
import com.flvisual.modules.SkyColorModule;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void flvisual$skyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        SkyColorModule m = ModuleManager.get(SkyColorModule.class);
        if (m == null || !m.isEnabled()) return;
        ClientWorld self = (ClientWorld) (Object) this;
        if (self.getRegistryKey() == World.NETHER && !m.nether.get()) return;
        if (self.getRegistryKey() == World.END && !m.end.get()) return;

        int c = m.resolved();
        double k = 1.0;
        if (m.dayNight.get()) k = 0.15 + 0.85 * Math.max(0f, Math.min(1f, self.getSkyBrightness(tickDelta)));
        cir.setReturnValue(new Vec3d(((c >> 16) & 255) / 255.0 * k, ((c >> 8) & 255) / 255.0 * k, (c & 255) / 255.0 * k));
    }

    @Inject(method = "getCloudsColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void flvisual$cloudsColor(float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        SkyColorModule m = ModuleManager.get(SkyColorModule.class);
        if (m == null || !m.isEnabled() || !m.clouds.get()) return;
        int c = m.resolveClouds();
        cir.setReturnValue(new Vec3d(((c >> 16) & 255) / 255.0, ((c >> 8) & 255) / 255.0, (c & 255) / 255.0));
    }
}
