package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin extends AbstractContainerWidget {
	@Shadow
	private EditBox searchBox;

	protected RecipeBookComponentMixin(int x, int y, int width, int height, Component message) {
		super(x, y, width, height, message);
	}

	@Inject(method = "nextFocusPath", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableRecipeBookFocus(FocusNavigationEvent event, CallbackInfoReturnable<ComponentPath> cir) {
		if (!VanillaXConfig.get().keyboardNavigation) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "mouseClicked", at = @At("RETURN"))
	private void vanillax$clearRecipeBookButtonFocus(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!VanillaXConfig.get().keyboardNavigation && this.getFocused() != this.searchBox) {
			this.setFocused(null);
		}
	}

	@Inject(method = {"focusOverlay", "closeOverlay"}, at = @At("RETURN"))
	private void vanillax$clearRecipeOverlayFocus(CallbackInfo info) {
		if (!VanillaXConfig.get().keyboardNavigation && this.getFocused() != this.searchBox) {
			this.setFocused(null);
		}
	}
}
