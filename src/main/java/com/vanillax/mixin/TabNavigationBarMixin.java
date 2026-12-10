package com.vanillax.mixin;

import com.vanillax.VanillaXClient;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TabNavigationBar.class)
public class TabNavigationBarMixin {
	@Inject(method = "nextFocusPath", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableContainerTabBarFocus(FocusNavigationEvent event, CallbackInfoReturnable<ComponentPath> cir) {
		if (VanillaXClient.isLegacyContainerNavigation()) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void vanillax$disableContainerTabBarShortcuts(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (VanillaXClient.isLegacyContainerNavigation()) {
			cir.setReturnValue(false);
		}
	}
}
