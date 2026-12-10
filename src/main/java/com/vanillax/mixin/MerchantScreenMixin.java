package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {
	@Shadow
	private ScrollableLayout tradeArea;

	protected MerchantScreenMixin(MerchantMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@WrapOperation(
		method = "keyPressed",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;matches(Lnet/minecraft/client/input/KeyEvent;)Z")
	)
	private boolean vanillax$disableRepeatTradeHotkey(KeyMapping mapping, KeyEvent event, Operation<Boolean> original) {
		return VanillaXConfig.get().keyboardNavigation && original.call(mapping, event);
	}

	@WrapOperation(
		method = "mouseClicked",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;matchesMouse(Lnet/minecraft/client/input/MouseButtonEvent;)Z")
	)
	private boolean vanillax$disableRepeatTradeMouseKey(KeyMapping mapping, MouseButtonEvent event, Operation<Boolean> original) {
		return VanillaXConfig.get().keyboardNavigation && original.call(mapping, event);
	}

	@WrapOperation(
		method = "createScrollableLayout",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/ScrollableLayout;allowTabNavigationInside(Z)V"
		)
	)
	private void vanillax$allowTabThroughTrades(ScrollableLayout layout, boolean allow, Operation<Void> original) {
		original.call(layout, !VanillaXConfig.get().keyboardNavigation || allow);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (super.mouseScrolled(x, y, scrollX, scrollY)) {
			return true;
		}
		if (!VanillaXConfig.get().keyboardNavigation && this.tradeArea != null) {
			this.tradeArea.setScrollAmount(this.tradeArea.getScrollAmount() - scrollY * 20.0);
			return true;
		}
		return false;
	}
}
