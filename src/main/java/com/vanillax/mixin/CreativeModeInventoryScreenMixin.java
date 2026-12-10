package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin extends Screen {
	@Shadow
	private static CreativeModeTab selectedTab;

	@Shadow
	private EditBox searchBox;

	protected CreativeModeInventoryScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "showTab", at = @At("TAIL"))
	private void vanillax$syncCreativeSearchBoxFocus(CreativeModeTab tab, CallbackInfo info) {
		if (VanillaXConfig.get().keyboardNavigation || this.searchBox == null) {
			return;
		}

		if (selectedTab.getType() == CreativeModeTab.Type.SEARCH) {
			this.searchBox.setCanLoseFocus(false);
			this.setFocused(this.searchBox);
		} else {
			this.searchBox.setCanLoseFocus(true);
			if (this.getFocused() == this.searchBox) {
				this.setFocused(null);
			}
		}
	}

	@Inject(method = "mouseClicked", at = @At("RETURN"))
	private void vanillax$keepCreativeSearchBoxFocusedAfterClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!VanillaXConfig.get().keyboardNavigation
			&& selectedTab.getType() == CreativeModeTab.Type.SEARCH
			&& this.searchBox != null
			&& this.searchBox.isVisible()) {
			this.setFocused(this.searchBox);
		}
	}
}
