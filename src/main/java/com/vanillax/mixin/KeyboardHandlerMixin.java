package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import com.vanillax.VanillaXClient;
import com.vanillax.ZoomController;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "keyPress", at = @At("HEAD"))
	private void vanillax$handleKeys(long handle, int action, KeyEvent event, CallbackInfo info) {
		if (handle == 0L || handle != this.minecraft.getWindow().handle()) {
			return;
		}

		ZoomController.handleKey(this.minecraft, InputConstants.getKey(event), action);
	}

	@WrapOperation(
		method = "keyPress",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V")
	)
	private void vanillax$keepMouseInputTypeInContainer(Minecraft instance, InputType inputType, Operation<Void> original) {
		if (VanillaXClient.isLegacyContainerNavigation(instance)) {
			return;
		}
		if (inputType == InputType.KEYBOARD_SELECTION && VanillaXClient.isLegacyInGameNavigation(instance)) {
			return;
		}
		original.call(instance, inputType);
	}
}
