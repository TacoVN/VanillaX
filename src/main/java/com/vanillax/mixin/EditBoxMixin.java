package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EditBox.class)
public class EditBoxMixin {
	@Inject(method = "isInEditMode", at = @At("HEAD"), cancellable = true)
	private void vanillax$alwaysAllowEditingWhenFocused(CallbackInfoReturnable<Boolean> cir) {
		if (!VanillaXConfig.get().uiNavigation) {
			cir.setReturnValue(((EditBox) (Object) this).isFocused());
		}
	}
}
