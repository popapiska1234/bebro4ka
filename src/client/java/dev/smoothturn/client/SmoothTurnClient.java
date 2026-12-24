package dev.smoothturn.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Camera;
import dev.smoothturn.client.mixin.CameraRotationInvoker;
import dev.smoothturn.client.mixin.MinecraftAttackInvoker;
import net.minecraft.resources.Identifier;

public final class SmoothTurnClient implements ClientModInitializer {
    private static final long ANIMATION_NS = 50_000_000L;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("smoothturn", "main")
    );
    private static final KeyMapping TRIGGER = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.smoothturn.trigger", InputConstants.Type.MOUSE,
                    InputConstants.MOUSE_BUTTON_4, CATEGORY)
    );
    private static long animationStart;
    private static float startYaw, startPitch;
    private static boolean active;

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TRIGGER.consumeClick()) {
                if (client.player != null && !active) {
                    startYaw = client.player.getYRot();
                    startPitch = client.player.getXRot();
                    animationStart = System.nanoTime();
                    client.player.setYRot(startYaw + 180.0f);
                    active = true;
                }
            }
            if (active && System.nanoTime() - animationStart >= ANIMATION_NS) {
                active = false;
                if (client.player != null) {
                    ((MinecraftAttackInvoker) client).smoothturn$startAttack();
                    client.player.setYRot(startYaw);
                    client.player.setXRot(startPitch);
                }
            }
        });
    }

    public static void applyCameraAnimation(Camera camera, CameraRotationInvoker invoker) {
        if (!active) return;
        float t = Math.min(1.0f, (System.nanoTime() - animationStart) / (float) ANIMATION_NS);
        float phase = t < 0.5f ? smooth(t * 2.0f) : 1.0f - smooth((t - 0.5f) * 2.0f);
        invoker.smoothturn$setRotation(startYaw + 180.0f * phase, startPitch);
    }
    private static float smooth(float x) { return x * x * (3.0f - 2.0f * x); }
}
