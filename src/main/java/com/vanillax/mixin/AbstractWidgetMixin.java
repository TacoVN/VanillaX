package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXClient;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ItemTabButton;
import net.minecraft.client.gui.components.inventory.EnchantmentOptionButton;
import net.minecraft.client.gui.components.inventory.IconRadioButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractWidget.class)
public class AbstractWidgetMixin {
	@WrapOperation(
		method = {"extractRenderState", "isMouseOver"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/InputType;isMouse()Z")
	)
	private boolean vanillax$allowHoverRegardlessOfInputType(InputType inputType, Operation<Boolean> original) {
		return VanillaXClient.isLegacyInGameNavigation() || original.call(inputType);
	}

	@Inject(method = "nextFocusPath", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableContainerButtonFocus(FocusNavigationEvent event, CallbackInfoReturnable<ComponentPath> cir) {
		if (!VanillaXConfig.get().keyboardNavigation && ((Object) this instanceof EnchantmentOptionButton || (Object) this instanceof IconRadioButton)) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "isHighlighted", at = @At("HEAD"), cancellable = true)
	private void vanillax$restoreContainerHighlight(CallbackInfoReturnable<Boolean> cir) {
		if (!((Object) this instanceof SlotWidget) && VanillaXClient.isLegacyInGameNavigation()) {
			AbstractWidget self = (AbstractWidget) (Object) this;
			cir.setReturnValue(self.isHovered() || self.isFocused());
		}
	}

	@Inject(method = "extractTooltipForNextRenderPass", at = @At("HEAD"), cancellable = true)
	private void vanillax$hideNewContainerTooltips(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if (VanillaXConfig.get().keyboardNavigation) {
			return;
		}

		if ((Object) this instanceof ItemTabButton itemTab && itemTab.tab() instanceof RecipeBookComponent.TabInfo) {
			info.cancel();
			return;
		}

		if ((Object) this instanceof ImageButton && this.getClass().getEnclosingClass() == AbstractRecipeBookScreen.class) {
			info.cancel();
		}
	}
}
