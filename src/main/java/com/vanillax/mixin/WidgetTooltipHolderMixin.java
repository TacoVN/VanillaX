package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXClient;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WidgetTooltipHolder.class)
public class WidgetTooltipHolderMixin {
	@WrapOperation(
		method = "refreshTooltipForNextRenderPass",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Tooltip;besideCursor()Z")
	)
	private boolean vanillax$positionContainerTooltipBesideCursor(Tooltip tooltip, Operation<Boolean> original) {
		return VanillaXClient.isLegacyContainerNavigation() || original.call(tooltip);
	}
}
