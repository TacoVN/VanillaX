package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.lwjgl.sdl.SDLMouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow
	private boolean cursorHidden;

	@Inject(method = "onInputTypeChanged", at = @At("HEAD"), cancellable = true)
	private void vanillax$keepCursorVisible(InputType type, CallbackInfo info) {
		if (!VanillaXConfig.get().uiNavigation && type.isKeyboard()) {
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
	private void vanillax$ignoreMouseSwitch(Minecraft instance, InputType inputType, Operation<Void> original) {
		if (VanillaXConfig.get().uiNavigation) {
			original.call(instance, inputType);
		}
	}
}
