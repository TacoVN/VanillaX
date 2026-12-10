package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.MerchantScreen$TradeOfferButton")
public class MerchantTradeOfferButtonMixin {
	@Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true)
	private void vanillax$hideFocusNarrationTooltip(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if (!VanillaXConfig.get().keyboardNavigation && !((AbstractWidget) (Object) this).isHovered()) {
			info.cancel();
		}
	}
}
