package com.flvisual.mixin;

import com.flvisual.modules.CustomFogModule;
import com.flvisual.modules.ModuleManager;
import com.flvisual.modules.SkyColorModule;
import net.minecraft.client.render.BackgroundRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true, require = 0)
    private static void flvisual$fogColor(CallbackInfoReturnable<Vector4f> cir) {
        CustomFogModule fog = ModuleManager.get(CustomFogModule.class);
        SkyColorModule sky = ModuleManager.get(SkyColorModule.class);
        int c;
        if (fog != null && fog.isEnabled()) c = fog.color.argb();
        else if (sky != null && sky.isEnabled() && sky.matchFog.get()) c = sky.resolved();
        else return;
        Vector4f old = cir.getReturnValue();
        cir.setReturnValue(new Vector4f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, old != null ? old.w : 1f));
    }
}
