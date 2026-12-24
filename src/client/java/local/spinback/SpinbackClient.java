package local.spinback;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public final class SpinbackClient implements ClientModInitializer {
    private static final long ANIMATION_NS = 50_000_000L;
    private boolean mouse4WasDown;
    private long startedAt;
    private float startYaw, startPitch;
    private boolean running;

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null || client.getWindow() == null) { running = false; return; }
        boolean down = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_4) == GLFW.GLFW_PRESS;
        if (down && !mouse4WasDown && !running) {
            startYaw = client.player.getYaw(); startPitch = client.player.getPitch();
            startedAt = System.nanoTime(); running = true;
        }
        mouse4WasDown = down;
        if (!running) return;

        float progress = Math.min(1.0f, (System.nanoTime() - startedAt) / (float) ANIMATION_NS);
        float phase = progress < 0.5f ? smooth(progress * 2.0f) : 1.0f - smooth((progress - 0.5f) * 2.0f);
        client.player.setYaw(startYaw + 180.0f * phase);
        client.player.setPitch(startPitch);
        if (progress >= 1.0f) {
            client.player.setYaw(startYaw); client.player.setPitch(startPitch);
            Entity target = client.targetedEntity;
            if (client.interactionManager != null) {
                if (target != null) {
                    client.interactionManager.attackEntity(client.player, target);
                    client.player.swingHand(Hand.MAIN_HAND);
                } else client.doAttack();
            }
            running = false;
        }
    }
    private static float smooth(float x) { return x * x * (3.0f - 2.0f * x); }
}
