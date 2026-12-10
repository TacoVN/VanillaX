package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.gui.GuiPipeline;
import com.vanillax.VanillaXConfig;
import com.vanillax.gui.FoodHudOverlay;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {
	private static final Identifier PUMPKIN_OVERLAY = Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png");
	private static final Identifier CROSSHAIR_SPRITE = Identifier.withDefaultNamespace("hud/crosshair");
	private static final String WITHERED_HEART_PREFIX = "hud/heart/withered_";
	private static final String CONTAINER_HEART_PREFIX = "hud/heart/container";
	private static final int WITHER_HEART_BODY = 0xFF736156;

	@Shadow
	@Final
	private Minecraft minecraft;

	@Unique
	private int @Nullable [] vanillax$foodIconY;
	@Unique
	private int vanillax$foodIconIndex;
	@Unique
	private int @Nullable [] vanillax$heartY;
	@Unique
	private int vanillax$heartCursor;
	@Unique
	private int vanillax$healthContainerCount;
	@Unique
	private boolean vanillax$trackingHearts;
	@Unique
	private boolean vanillax$trackingFood;

	private static final byte EDGE = 1;
	private static final byte BODY = 2;
	private static final byte SHINE = 3;
	private static final byte EYE_DIM = 4;
	private static final byte EYE_BRIGHT = 5;

	private static final byte[][] WITHER_HEART_FULL = {
		{0, 0, 0, 0, 0, 0, 0, 0, 0},
		{0, 0, BODY, BODY, 0, BODY, BODY, 0, 0},
		{0, BODY, SHINE, BODY, BODY, BODY, BODY, BODY, 0},
		{0, BODY, BODY, BODY, BODY, BODY, BODY, BODY, 0},
		{0, EDGE, BODY, BODY, BODY, BODY, BODY, EDGE, 0},
		{0, 0, EDGE, BODY, BODY, BODY, EDGE, 0, 0},
		{0, 0, 0, EDGE, BODY, EDGE, 0, 0, 0},
		{0, 0, 0, 0, EDGE, 0, 0, 0, 0},
		{0, 0, 0, 0, 0, 0, 0, 0, 0}
	};

	private static final byte[][] WITHER_HEART_HALF = {
		{0, 0, 0, 0, 0, 0, 0, 0, 0},
		{0, 0, BODY, BODY, 0, 0, 0, 0, 0},
		{0, BODY, SHINE, BODY, BODY, 0, 0, 0, 0},
		{0, BODY, BODY, BODY, BODY, 0, 0, 0, 0},
		{0, EDGE, BODY, BODY, BODY, 0, 0, 0, 0},
		{0, 0, EDGE, BODY, BODY, 0, 0, 0, 0},
		{0, 0, 0, EDGE, BODY, 0, 0, 0, 0},
		{0, 0, 0, 0, EDGE, 0, 0, 0, 0},
		{0, 0, 0, 0, 0, 0, 0, 0, 0}
	};

	private static final byte[][] WITHER_HARDCORE_HEART_FULL = {
		{0, 0, 0, 0, 0, 0, 0, 0, 0},
		{0, 0, BODY, BODY, 0, BODY, BODY, 0, 0},
		{0, BODY, SHINE, BODY, BODY, BODY, EYE_DIM, BODY, 0},
		{0, BODY, EYE_DIM, EYE_BRIGHT, BODY, EYE_BRIGHT, EYE_DIM, BODY, 0},
		{0, EDGE, BODY, EYE_DIM, BODY, EYE_DIM, BODY, EDGE, 0},
		{0, 0, EDGE, BODY, BODY, BODY, EDGE, 0, 0},
		{0, 0, 0, EDGE, BODY, EDGE, 0, 0, 0},
		{0, 0, 0, 0, EDGE, 0, 0, 0, 0},
		{0, 0, 0, 0, 0, 0, 0, 0, 0}
	};

	private static final byte[][] WITHER_HARDCORE_HEART_HALF = {
		{0, 0, 0, 0, 0, 0, 0, 0, 0},
		{0, 0, BODY, BODY, 0, 0, 0, 0, 0},
		{0, BODY, SHINE, BODY, BODY, 0, 0, 0, 0},
		{0, BODY, EYE_DIM, EYE_BRIGHT, BODY, 0, 0, 0, 0},
		{0, EDGE, BODY, EYE_DIM, BODY, 0, 0, 0, 0},
		{0, 0, EDGE, BODY, BODY, 0, 0, 0, 0},
		{0, 0, 0, EDGE, BODY, 0, 0, 0, 0},
		{0, 0, 0, 0, EDGE, 0, 0, 0, 0},
		{0, 0, 0, 0, 0, 0, 0, 0, 0}
	};

	@Inject(method = "extractHearts", at = @At("HEAD"))
	private void vanillax$beginExtractHearts(
		GuiGraphicsExtractor graphics,
		Player player,
		int xLeft,
		int yLineBase,
		int healthRowHeight,
		int heartOffsetIndex,
		float maxHealth,
		int currentHealth,
		int oldHealth,
		int absorption,
		boolean blink,
		CallbackInfo info
	) {
		if (!VanillaXConfig.get().foodInfo) {
			this.vanillax$trackingHearts = false;
			return;
		}

		this.vanillax$healthContainerCount = Math.max(0, Mth.ceil(maxHealth / 2.0));
		this.vanillax$heartCursor = this.vanillax$healthContainerCount + Mth.ceil(absorption / 2.0) - 1;
		this.vanillax$heartY = FoodHudOverlay.ensureCapacity(this.vanillax$heartY, this.vanillax$healthContainerCount);
		this.vanillax$trackingHearts = true;
	}

	@Inject(method = "extractHearts", at = @At("TAIL"))
	private void vanillax$endExtractHearts(
		GuiGraphicsExtractor graphics,
		Player player,
		int xLeft,
		int yLineBase,
		int healthRowHeight,
		int heartOffsetIndex,
		float maxHealth,
		int currentHealth,
		int oldHealth,
		int absorption,
		boolean blink,
		CallbackInfo info
	) {
		if (!this.vanillax$trackingHearts) {
			return;
		}

		this.vanillax$trackingHearts = false;
		if (this.vanillax$heartY != null) {
			FoodHudOverlay.renderEstimatedHealth(
				graphics,
				player,
				xLeft,
				maxHealth,
				currentHealth,
				this.vanillax$healthContainerCount,
				this.vanillax$heartY
			);
		}
	}

	@WrapOperation(
		method = "extractHeart",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
		)
	)
	private void vanillax$witherHearts(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier sprite,
		int x,
		int y,
		int width,
		int height,
		Operation<Void> original
	) {
		String path = sprite.getPath();
		if (this.vanillax$trackingHearts && this.vanillax$heartY != null && path.startsWith(CONTAINER_HEART_PREFIX)) {
			int idx = this.vanillax$heartCursor--;
			if (idx >= 0 && idx < this.vanillax$healthContainerCount && idx < this.vanillax$heartY.length) {
				this.vanillax$heartY[idx] = y;
			}
		}

		if (VanillaXConfig.get().witherHeartsFix && path.startsWith(WITHERED_HEART_PREFIX)) {
			boolean blinking = path.contains("blinking");
			boolean hardcore = path.contains("hardcore");
			boolean half = path.contains("_half");
			byte[][] mask = hardcore
				? (half ? WITHER_HARDCORE_HEART_HALF : WITHER_HARDCORE_HEART_FULL)
				: (half ? WITHER_HEART_HALF : WITHER_HEART_FULL);
			// Body is #736156; the edge, highlight and hardcore eyes are derived from it so the pixel art keeps its shading.
			int edge = blinking ? 0xFF68584E : 0xFF554840;
			int body = blinking ? 0xFF8C7669 : WITHER_HEART_BODY;
			int shine = blinking ? 0xFFBB9D8B : 0xFF998172;
			int eyeDim = blinking ? 0xFFB9AAA0 : 0xFFCCC1BA;
			int eyeBright = blinking ? 0xFFD9CFC8 : 0xFFE8E0DA;

			for (int row = 0; row < mask.length; row++) {
				byte[] line = mask[row];
				int column = 0;

				while (column < line.length) {
					byte value = line[column];

					if (value == 0) {
						column++;
						continue;
					}

					int start = column;

					while (column < line.length && line[column] == value) {
						column++;
					}

					int color = switch (value) {
						case EDGE -> edge;
						case BODY -> body;
						case SHINE -> shine;
						case EYE_DIM -> eyeDim;
						default -> eyeBright;
					};
					graphics.fill(x + start, y + row, x + column, y + row + 1, color);
				}
			}
			return;
		}

		original.call(graphics, pipeline, sprite, x, y, width, height);
	}

	@WrapOperation(
		method = "extractCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
		)
	)
	private void vanillax$centerCrosshair(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier sprite,
		int x,
		int y,
		int width,
		int height,
		Operation<Void> original
	) {
		VanillaXConfig config = VanillaXConfig.get();

		if (!config.crosshairFix || !CROSSHAIR_SPRITE.equals(sprite)) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
			return;
		}

		Window window = this.minecraft.getWindow();
		float scale = window.getGuiScale();
		if (scale <= 0.0F) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
			return;
		}

		float centeredX = Math.round((window.getWidth() - width * scale) / 2.0F) / scale;
		float centeredY = Math.round((window.getHeight() - height * scale) / 2.0F) / scale;

		if (Math.abs(centeredX - x) < 1.0e-4F && Math.abs(centeredY - y) < 1.0e-4F) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
			return;
		}

		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(centeredX - x, centeredY - y);
		original.call(graphics, pipeline, sprite, x, y, width, height);
		pose.popMatrix();
	}

	@WrapOperation(
		method = "extractTextureOverlay",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIII)V"
		)
	)
	private void vanillax$pumpkinOpacity(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier texture,
		int x,
		int y,
		float u,
		float v,
		int width,
		int height,
		int textureWidth,
		int textureHeight,
		int color,
		Operation<Void> original
	) {
		VanillaXConfig config = VanillaXConfig.get();

		if (PUMPKIN_OVERLAY.equals(texture)) {
			if (config.pumpkinOpacity == 0) {
				return;
			}
			if (config.pumpkinOpacity != 100) {
				color = applyColorAlpha(color, config.pumpkinAlpha());
			}
		}

		original.call(graphics, pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight, color);
	}

	@Inject(method = "extractFood", at = @At("HEAD"))
	private void vanillax$beginExtractFood(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo info) {
		if (!VanillaXConfig.get().foodInfo) {
			this.vanillax$trackingFood = false;
			return;
		}

		this.vanillax$foodIconIndex = 0;
		this.vanillax$foodIconY = FoodHudOverlay.ensureCapacity(this.vanillax$foodIconY, 10);
		Arrays.fill(this.vanillax$foodIconY, yLineBase);
		this.vanillax$trackingFood = true;
	}

	@WrapOperation(
		method = "extractFood",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
			ordinal = 0
		)
	)
	private void vanillax$recordFoodIconY(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier sprite,
		int x,
		int y,
		int width,
		int height,
		Operation<Void> original
	) {
		if (this.vanillax$trackingFood && this.vanillax$foodIconY != null && this.vanillax$foodIconIndex < this.vanillax$foodIconY.length) {
			this.vanillax$foodIconY[this.vanillax$foodIconIndex++] = y;
		}
		original.call(graphics, pipeline, sprite, x, y, width, height);
	}

	@Inject(method = "extractFood", at = @At("TAIL"))
	private void vanillax$extractFoodInfo(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo info) {
		if (!this.vanillax$trackingFood) {
			return;
		}

		this.vanillax$trackingFood = false;
		if (this.vanillax$foodIconY != null) {
			FoodHudOverlay.renderFoodOverlays(graphics, player, yLineBase, xRight, this.vanillax$foodIconY);
		}
	}

	private static int applyColorAlpha(int color, float alpha) {
		if (alpha >= 1.0F) {
			return color;
		}
		if (alpha <= 0.0F) {
			return color & 0x00FFFFFF;
		}

		int a = Math.round(((color >>> 24) & 0xFF) * alpha);
		return (a << 24) | (color & 0x00FFFFFF);
	}
}
