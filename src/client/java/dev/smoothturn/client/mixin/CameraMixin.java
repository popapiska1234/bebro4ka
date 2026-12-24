package dev.smoothturn.client.mixin;

import dev.smoothturn.client.SmoothTurnClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Inject(method = "update", at = @At("TAIL"))
    private void smoothturn$animate(DeltaTracker deltaTracker, CallbackInfo ci) {
        SmoothTurnClient.applyCameraAnimation((Camera) (Object) this, (CameraRotationInvoker) this);
    }
}
