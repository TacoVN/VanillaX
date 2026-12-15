package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractTextAreaWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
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
		return !VanillaXConfig.get().uiNavigation || original.call(inputType);
	}

	@Inject(method = "nextFocusPath", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableContainerButtonFocus(FocusNavigationEvent event, CallbackInfoReturnable<ComponentPath> cir) {
		if (!VanillaXConfig.get().uiNavigation && ((Object) this instanceof EnchantmentOptionButton || (Object) this instanceof IconRadioButton)) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "isHighlighted", at = @At("HEAD"), cancellable = true)
	private void vanillax$restoreLegacyHighlight(CallbackInfoReturnable<Boolean> cir) {
		if (VanillaXConfig.get().uiNavigation || (Object) this instanceof SlotWidget) {
			return;
		}
		AbstractWidget self = (AbstractWidget) (Object) this;
		if ((Object) this instanceof EditBox
			|| (Object) this instanceof AbstractTextAreaWidget
			|| (Object) this instanceof Checkbox) {
			cir.setReturnValue(self.isFocused());
			return;
		}
		cir.setReturnValue(self.isHovered() || self.isFocused());
	}

	@Inject(method = "extractTooltipForNextRenderPass", at = @At("HEAD"), cancellable = true)
	private void vanillax$hideNewContainerTooltips(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if (VanillaXConfig.get().uiNavigation) {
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
