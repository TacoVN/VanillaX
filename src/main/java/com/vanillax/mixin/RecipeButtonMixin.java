package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeButton.class)
public class RecipeButtonMixin {
	@Inject(method = "extractHighlight", at = @At("HEAD"), cancellable = true)
	private void vanillax$hideRecipeButtonSlotHighlight(GuiGraphicsExtractor graphics, Identifier sprite, CallbackInfo info) {
		if (!VanillaXConfig.get().keyboardNavigation) {
			info.cancel();
		}
	}
}
