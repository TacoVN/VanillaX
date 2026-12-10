package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenMixin {
	@Shadow
	public abstract boolean isInputCaptured();

	@Shadow
	private boolean tryRepeatLastRecipe(boolean shiftDown) {
		throw new AssertionError();
	}

	@WrapOperation(
		method = "keyPressed",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;closeOverlay()Z"
		)
	)
	private boolean vanillax$allowEscapeToCloseScreen(RecipeBookComponent<?> component, Operation<Boolean> original) {
		return VanillaXConfig.get().keyboardNavigation && original.call(component);
	}

	@WrapOperation(
		method = "keyPressed",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/KeyMapping;matches(Lnet/minecraft/client/input/KeyEvent;)Z"
		)
	)
	private boolean vanillax$disableRepeatRecipeHotkey(KeyMapping mapping, KeyEvent event, Operation<Boolean> original) {
		if (!VanillaXConfig.get().keyboardNavigation && mapping == Minecraft.getInstance().options.keyRepeatRecipeOrTrade) {
			return false;
		}
		return original.call(mapping, event);
	}

	@WrapOperation(
		method = "mouseClicked",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/KeyMapping;matchesMouse(Lnet/minecraft/client/input/MouseButtonEvent;)Z"
		)
	)
	private boolean vanillax$disableRepeatRecipeMouseKey(KeyMapping mapping, MouseButtonEvent event, Operation<Boolean> original) {
		return VanillaXConfig.get().keyboardNavigation && original.call(mapping, event);
	}

	@Inject(
		method = "keyPressed",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"
		),
		cancellable = true
	)
	private void vanillax$repeatRecipeOnSelection(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (!VanillaXConfig.get().keyboardNavigation && !this.isInputCaptured() && event.isSelection() && this.tryRepeatLastRecipe(event.hasShiftDown())) {
			cir.setReturnValue(true);
		}
	}
}
