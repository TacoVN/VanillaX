package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public class GuiMixin {
	@WrapOperation(
		method = "setScreen",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isInputCaptured()Z")
	)
	private boolean vanillax$alwaysClearFocusOnScreenChange(Screen screen, Operation<Boolean> original) {
		return !VanillaXConfig.get().uiNavigation || original.call(screen);
	}

	@WrapOperation(
		method = "setScreen",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V")
	)
	private void vanillax$resetInputTypeToNone(Minecraft instance, InputType inputType, Operation<Void> original) {
		original.call(instance, !VanillaXConfig.get().uiNavigation ? InputType.NONE : inputType);
	}
}
