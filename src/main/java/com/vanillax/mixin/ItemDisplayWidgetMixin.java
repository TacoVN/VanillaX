package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ItemDisplayWidget;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemDisplayWidget.class)
public class ItemDisplayWidgetMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	@Final
	private ItemStack itemStack;

	@Shadow
	@Final
	private boolean tooltip;

	@Inject(method = "extractWidgetRenderState", at = @At("TAIL"))
	private void vanillax$drawLegacyFocusOutline(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if (!VanillaXConfig.get().uiNavigation) {
			ItemDisplayWidget self = (ItemDisplayWidget) (Object) this;
			if (self.isFocused()) {
				graphics.outline(self.getX(), self.getY(), self.getWidth(), self.getHeight(), -1);
			}
		}
	}

	@Inject(method = "extractTooltipForNextRenderPass", at = @At("HEAD"), cancellable = true)
	private void vanillax$hoverOnlyLegacyTooltip(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if (VanillaXConfig.get().uiNavigation) {
			return;
		}
		ItemDisplayWidget self = (ItemDisplayWidget) (Object) this;
		if (this.tooltip && self.isHovered()) {
			graphics.setTooltipForNextFrame(this.minecraft.font, this.itemStack, graphics.mouseX(), graphics.mouseY());
		}
		info.cancel();
	}
}
