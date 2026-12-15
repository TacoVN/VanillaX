package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AtmosphericFogEnvironment.class)
public class AtmosphericFogEnvironmentMixin {
	@Shadow
	private float rainFogMultiplier;

	@Inject(method = "updateRainFogState", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableRainFog(Camera camera, ClientLevel level, DeltaTracker deltaTracker, CallbackInfo info) {
		if (!VanillaXConfig.get().fog) {
			this.rainFogMultiplier = 0.0F;
			info.cancel();
		}
	}
}
