package dev.smoothturn.client.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface CameraRotationInvoker {
    @Invoker("setRotation")
    void smoothturn$setRotation(float yaw, float pitch);
}
