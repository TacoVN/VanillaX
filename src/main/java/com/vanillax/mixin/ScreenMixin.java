package com.vanillax.mixin;

import com.vanillax.ContainerPreviewController;
import com.vanillax.gui.ContainerPreviewRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
	@Shadow
	@Final
	protected Minecraft minecraft;

	@Shadow
	@Final
	protected Font font;

	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
	private void vanillax$beginContainerRender(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if ((Object) this instanceof AbstractContainerScreen<?>) {
			ContainerPreviewController.clearPreviewBounds();
			ContainerPreviewRenderer.clearPendingPreview();
		}
	}

	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("TAIL"))
	private void vanillax$renderContainerPreview(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if ((Object) this instanceof AbstractContainerScreen<?> containerScreen) {
			ContainerPreviewRenderer.renderPendingPreview(graphics, this.font, this.minecraft, containerScreen);
		}
	}
}
