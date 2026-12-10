package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerWidget.class)
public class AbstractContainerWidgetMixin {
	@Inject(method = "nextFocusPath", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableSlotGroupFocus(FocusNavigationEvent event, CallbackInfoReturnable<ComponentPath> cir) {
		if ((Object) this instanceof SlotGroup && !VanillaXConfig.get().keyboardNavigation) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableSlotGroupClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof SlotGroup && !VanillaXConfig.get().keyboardNavigation) {
			cir.setReturnValue(false);
		}
	}
}
