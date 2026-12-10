package com.vanillax.mixin;

import com.vanillax.ZoomController;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void vanillax$applyZoomFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
		ZoomController.update(this.minecraft);
		if (ZoomController.isActive()) {
			cir.setReturnValue(Math.max(1.0F, cir.getReturnValue() * (float) ZoomController.fovScale()));
		}
	}
}
