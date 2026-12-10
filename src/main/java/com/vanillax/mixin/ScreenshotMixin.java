package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.vanillax.ContainerPreviewController;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Screenshot.class)
public class ScreenshotMixin {
	@WrapOperation(
		method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/Screenshot;takeScreenshot(Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"
		)
	)
	private static void vanillax$cropActiveContainerPreview(
		RenderTarget target,
		int downscaleFactor,
		Consumer<NativeImage> imageConsumer,
		Operation<Void> original,
		@Local(argsOnly = true) @Nullable String forceName
	) {
		Minecraft minecraft = Minecraft.getInstance();
		ContainerPreviewController.PreviewBounds bounds = (forceName == null
			&& downscaleFactor == 1
			&& minecraft != null
			&& minecraft.gameRenderer != null
			&& target == minecraft.gameRenderer.mainRenderTarget())
			? ContainerPreviewController.activePreviewBounds(minecraft)
			: null;

		if (bounds == null) {
			original.call(target, downscaleFactor, imageConsumer);
			return;
		}

		original.call(target, downscaleFactor, (Consumer<NativeImage>) image -> {
			NativeImage output;
			try {
				output = cropToBounds(image, bounds);
			} catch (RuntimeException exception) {
				image.close();
				throw exception;
			}
			if (output != image) {
				image.close();
			}
			imageConsumer.accept(output);
		});
	}

	private static NativeImage cropToBounds(NativeImage source, ContainerPreviewController.PreviewBounds bounds) {
		int srcWidth = source.getWidth();
		int srcHeight = source.getHeight();
		float scale = bounds.scale();
		if (scale <= 0.0F || srcWidth <= 0 || srcHeight <= 0) {
			return source;
		}

		int x0 = Math.clamp(Math.round(bounds.x() * scale), 0, srcWidth);
		int y0 = Math.clamp(Math.round(bounds.y() * scale), 0, srcHeight);
		int x1 = Math.clamp(Math.round((bounds.x() + bounds.width()) * scale), 0, srcWidth);
		int y1 = Math.clamp(Math.round((bounds.y() + bounds.height()) * scale), 0, srcHeight);
		int cropWidth = x1 - x0;
		int cropHeight = y1 - y0;
		if (cropWidth <= 0 || cropHeight <= 0) {
			return source;
		}

		NativeImage cropped = new NativeImage(source.format(), cropWidth, cropHeight, false);
		try {
			source.copyRect(cropped, x0, y0, 0, 0, cropWidth, cropHeight, false, false);
			clearRoundedCorners(cropped, bounds, x0, y0);
			return cropped;
		} catch (RuntimeException exception) {
			cropped.close();
			throw exception;
		}
	}

	private static void clearRoundedCorners(
		NativeImage image,
		ContainerPreviewController.PreviewBounds bounds,
		int x0,
		int y0
	) {
		int w = bounds.width();
		int h = bounds.height();

		// Match exact transparent corner pixels of Vanilla textures/gui/container/shulker_box.png.
		clearGuiRect(image, bounds, x0, y0, 0, 0, 2, 1);
		clearGuiRect(image, bounds, x0, y0, 0, 1, 1, 1);

		clearGuiRect(image, bounds, x0, y0, w - 3, 0, 3, 1);
		clearGuiRect(image, bounds, x0, y0, w - 2, 1, 2, 1);
		clearGuiRect(image, bounds, x0, y0, w - 1, 2, 1, 1);

		clearGuiRect(image, bounds, x0, y0, 0, h - 3, 1, 1);
		clearGuiRect(image, bounds, x0, y0, 0, h - 2, 2, 1);
		clearGuiRect(image, bounds, x0, y0, 0, h - 1, 3, 1);

		clearGuiRect(image, bounds, x0, y0, w - 1, h - 2, 1, 1);
		clearGuiRect(image, bounds, x0, y0, w - 2, h - 1, 2, 1);
	}

	private static void clearGuiRect(
		NativeImage image,
		ContainerPreviewController.PreviewBounds bounds,
		int x0,
		int y0,
		int gx,
		int gy,
		int gw,
		int gh
	) {
		float scale = bounds.scale();
		int px0 = Math.clamp(Math.round((bounds.x() + gx) * scale) - x0, 0, image.getWidth());
		int py0 = Math.clamp(Math.round((bounds.y() + gy) * scale) - y0, 0, image.getHeight());
		int px1 = Math.clamp(Math.round((bounds.x() + gx + gw) * scale) - x0, 0, image.getWidth());
		int py1 = Math.clamp(Math.round((bounds.y() + gy + gh) * scale) - y0, 0, image.getHeight());
		for (int py = py0; py < py1; py++) {
			for (int px = px0; px < px1; px++) {
				image.setPixelABGR(px, py, 0);
			}
		}
	}
}
