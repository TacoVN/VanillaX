package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXClient;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@WrapOperation(
		method = "keyPress",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isInputCaptured()Z")
	)
	private boolean vanillax$bypassInputCapturedCheck(Screen screen, Operation<Boolean> original) {
		return VanillaXConfig.get().uiNavigation && original.call(screen);
	}

	@WrapOperation(
		method = "keyPress",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;repeat()Z")
	)
	private boolean vanillax$bypassRepeatCheck(KeyEvent event, Operation<Boolean> original) {
		return VanillaXConfig.get().uiNavigation && original.call(event);
	}

	@WrapOperation(
		method = "keyPress",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V")
	)
	private void vanillax$filterKeyboardInputTypeSwitch(Minecraft instance, InputType inputType, Operation<Void> original) {
		if (VanillaXClient.isLegacyContainerNavigation(instance)) {
			return;
		}
		if (inputType == InputType.KEYBOARD_SELECTION && !VanillaXConfig.get().uiNavigation) {
			return;
		}
		original.call(instance, inputType);
	}
}
