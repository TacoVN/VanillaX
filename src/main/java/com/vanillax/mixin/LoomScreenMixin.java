package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.LoomMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LoomScreen.class)
public abstract class LoomScreenMixin extends AbstractContainerScreen<LoomMenu> {
	@Shadow
	private ScrollableLayout recipeArea;

	@Shadow
	private boolean showingPatterns;

	protected LoomScreenMixin(LoomMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (super.mouseScrolled(x, y, scrollX, scrollY)) {
			return true;
		}
		if (!VanillaXConfig.get().keyboardNavigation && this.showingPatterns && this.recipeArea != null) {
			this.recipeArea.setScrollAmount(this.recipeArea.getScrollAmount() - scrollY * 14.0);
			return true;
		}
		return false;
	}
}
