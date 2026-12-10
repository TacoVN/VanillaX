package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXClient;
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
	private boolean vanillax$allowSelectionHoverRegardlessOfInputType(InputType inputType, Operation<Boolean> original) {
		return VanillaXClient.isLegacyInGameNavigation() || original.call(inputType);
	}
}
