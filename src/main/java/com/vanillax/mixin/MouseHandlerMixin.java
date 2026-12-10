package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import com.vanillax.VanillaXClient;
import com.vanillax.ZoomController;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.joml.Vector2i;
import org.lwjgl.sdl.SDLMouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	private double accumulatedDX;

	@Shadow
	private double accumulatedDY;

	@Shadow
	private boolean cursorHidden;

	@Inject(method = "onInputTypeChanged", at = @At("HEAD"), cancellable = true)
	private void vanillax$keepCursorVisibleInGame(InputType type, CallbackInfo info) {
		if (VanillaXClient.isLegacyInGameNavigation(this.minecraft) && type.isKeyboard()) {
			if (this.cursorHidden) {
				this.cursorHidden = false;
				SDLMouse.SDL_ShowCursor();
			}
			info.cancel();
		}
	}

	@WrapOperation(
		method = {"onMove", "onScroll"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V"
		)
	)
	private void vanillax$ignoreInGameMouseSwitch(Minecraft instance, InputType inputType, Operation<Void> original) {
		if (!VanillaXClient.isLegacyInGameNavigation(instance)) {
			original.call(instance, inputType);
		}
	}

	@WrapOperation(
		method = "onScroll",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/ScrollWheelHandler;onMouseScroll(DD)Lorg/joml/Vector2i;"
		)
	)
	private Vector2i vanillax$scrollZoom(ScrollWheelHandler handler, double xOffset, double yOffset, Operation<Vector2i> original) {
		Vector2i wheelXY = original.call(handler, xOffset, yOffset);
		if (!ZoomController.isZooming()) {
			return wheelXY;
		}

		int wheel = wheelXY.y == 0 ? -wheelXY.x : wheelXY.y;
		if (wheel != 0) {
			ZoomController.handleScroll(wheel);
		}
		return new Vector2i(0, 0);
	}

	@Inject(method = "onButton", at = @At("HEAD"))
	private void vanillax$handleMouseKeys(long handle, MouseButtonInfo rawButtonInfo, int action, CallbackInfo info) {
		if (handle == 0L || handle != this.minecraft.getWindow().handle()) {
			return;
		}

		ZoomController.handleKey(this.minecraft, InputConstants.Type.MOUSE.getOrCreate(rawButtonInfo.button()), action);
	}

	@Inject(method = "turnPlayer", at = @At("HEAD"))
	private void vanillax$scaleMouseDuringZoom(double movementTime, CallbackInfo info) {
		if (ZoomController.isActive() && !this.minecraft.options.smoothCamera) {
			double scale = ZoomController.sensitivityScale();
			this.accumulatedDX *= scale;
			this.accumulatedDY *= scale;
		}
	}
}
