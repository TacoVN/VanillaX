package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends Screen {
	@Shadow
	private EditBox name;

	protected AnvilScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "subInit", at = @At("TAIL"))
	private void vanillax$lockAndFocusAnvilNameBox(CallbackInfo info) {
		if (!VanillaXConfig.get().keyboardNavigation && this.name != null) {
			this.name.setCanLoseFocus(false);
			this.setFocused(this.name);
		}
	}

	@Inject(method = "slotChanged", at = @At("TAIL"))
	private void vanillax$focusAnvilNameBoxOnInput(AbstractContainerMenu menu, int slotIndex, ItemStack stack, CallbackInfo info) {
		if (!VanillaXConfig.get().keyboardNavigation && slotIndex == 0 && this.name != null) {
			this.setFocused(this.name);
		}
	}
}
