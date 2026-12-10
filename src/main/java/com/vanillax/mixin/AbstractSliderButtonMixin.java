package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXClient;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.components.AbstractSliderButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSliderButton.class)
public class AbstractSliderButtonMixin {
	@WrapOperation(
		method = {"getSprite", "getHandleSprite"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/InputType;isKeyboard()Z")
	)
	private boolean vanillax$allowSliderHighlightWithoutKeyboardType(InputType inputType, Operation<Boolean> original) {
		return VanillaXClient.isLegacyInGameNavigation() || original.call(inputType);
	}
}
