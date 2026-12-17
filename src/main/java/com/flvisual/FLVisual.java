package com.flvisual;

import com.flvisual.config.ConfigManager;
import com.flvisual.cosmetics.ChinaHatFeatureRenderer;
import com.flvisual.gui.FLScreen;
import com.flvisual.modules.ModuleManager;
import com.flvisual.rendering.JumpCircleRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class FLVisual implements ClientModInitializer {
    public static final String MOD_ID = "flvisual";
    public static final String NAME = "FL Visual";

    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.flvisual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.flvisual"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new FLScreen());
            }
            ModuleManager.tick(mc);
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer renderer) {
                helper.register(new ChinaHatFeatureRenderer(renderer));
            }
        });

        JumpCircleRenderer.init();
    }
}
