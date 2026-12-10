package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OverlayRecipeComponent.class)
public class OverlayRecipeComponentMixin {
	@Inject(method = "focusFirstButton", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableOverlayAutoFocus(CallbackInfo info) {
		if (!VanillaXConfig.get().keyboardNavigation) {
			info.cancel();
		}
	}
}
