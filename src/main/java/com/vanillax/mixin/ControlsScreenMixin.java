package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.vanillax.SprintMode;
import com.vanillax.SprintOptionsAccess;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ControlsScreen.class)
public class ControlsScreenMixin {
	@ModifyReturnValue(method = "options", at = @At("RETURN"))
	private static OptionInstance<?>[] vanillax$replaceSprintOption(OptionInstance<?>[] original, Options options) {
		OptionInstance<?> toggleSprint = options.toggleSprint();
		for (int i = 0; i < original.length; i++) {
			if (original[i] == toggleSprint) {
				original[i] = SprintMode.createOption(options, (SprintOptionsAccess) options);
				break;
			}
		}
		return original;
	}
}
