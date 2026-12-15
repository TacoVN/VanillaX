package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSelectionList.class)
public class AbstractSelectionListMixin {
	@WrapOperation(
		method = "extractItem",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/InputType;isMouse()Z")
	)
	private boolean vanillax$suppressUnselectedHoverOutline(InputType inputType, Operation<Boolean> original) {
		return VanillaXConfig.get().uiNavigation && original.call(inputType);
	}
}
