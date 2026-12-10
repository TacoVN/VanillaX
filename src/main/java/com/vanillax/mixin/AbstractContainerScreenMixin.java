package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.vanillax.ContainerPreviewController;
import com.vanillax.VanillaXConfig;
import com.vanillax.gui.ContainerPreviewRenderer;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.EnchantmentOptionButton;
import net.minecraft.client.gui.components.inventory.IconRadioButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {
	protected AbstractContainerScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("HEAD"))
	private void vanillax$ensureMouseInputType(CallbackInfo info) {
		if (!VanillaXConfig.get().keyboardNavigation && !this.minecraft.getLastInputType().isMouse()) {
			this.minecraft.setLastInputType(InputType.MOUSE);
		}
	}

	@Inject(method = "extractRenderState", at = @At("HEAD"))
	private void vanillax$beginContainerRender(GuiGraphicsExtractor graphics, CallbackInfo info) {
		AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
		ContainerPreviewController.syncOpenContainer(this.minecraft, self);
		ContainerPreviewController.clearPreviewBounds();
		ContainerPreviewRenderer.clearPendingPreview();
	}

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void vanillax$renderContainerPreview(GuiGraphicsExtractor graphics, CallbackInfo info) {
		ContainerPreviewRenderer.renderPendingPreview(graphics, this.font, this.minecraft, (AbstractContainerScreen<?>) (Object) this);
	}

	@Inject(method = "removed", at = @At("HEAD"))
	private void vanillax$syncOnClose(CallbackInfo info) {
		ContainerPreviewController.syncOpenContainer(this.minecraft, (AbstractContainerScreen<?>) (Object) this);
		ContainerPreviewController.clearPreviewBounds();
		ContainerPreviewRenderer.clearPendingPreview();
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void vanillax$consumeKeysWhileInputCaptured(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (!VanillaXConfig.get().keyboardNavigation && this.isInputCaptured() && !event.isEscape()) {
			GuiEventListener focused = this.getFocused();
			if (focused != null) {
				focused.keyPressed(event);
			}
			cir.setReturnValue(true);
		}
	}

	@Inject(
		method = "keyPressed",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;keyInventory:Lnet/minecraft/client/KeyMapping;"),
		cancellable = true
	)
	private void vanillax$stopAfterHandledSuperKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir, @Local boolean handled) {
		if (!VanillaXConfig.get().keyboardNavigation && handled) {
			cir.setReturnValue(true);
		}
	}

	@WrapOperation(
		method = {"keyPressed", "keyReleased"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isSelection()Z")
	)
	private boolean vanillax$allowContainerSelectionKey(KeyEvent event, Operation<Boolean> original) {
		return VanillaXConfig.get().keyboardNavigation && original.call(event);
	}

	@WrapOperation(
		method = "mouseDragged",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;shouldAddSlotToQuickCraft(Lnet/minecraft/client/gui/components/inventory/SlotWidget;Lnet/minecraft/world/item/ItemStack;Z)Z"
		)
	)
	private boolean vanillax$allowQuickCraftDuringDoubleClick(
		AbstractContainerScreen<?> instance,
		SlotWidget slotWidget,
		ItemStack carried,
		boolean doubleClick,
		Operation<Boolean> original
	) {
		return original.call(instance, slotWidget, carried, VanillaXConfig.get().keyboardNavigation && doubleClick);
	}

	@Inject(
		method = "mouseDragged",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/Screen;mouseDragged(Lnet/minecraft/client/input/MouseButtonEvent;DD)Z"
		),
		cancellable = true
	)
	private void vanillax$blockWidgetDragWhileCarryingOrOverSlot(
		MouseButtonEvent event,
		double dx,
		double dy,
		CallbackInfoReturnable<Boolean> cir,
		@Local SlotWidget slotWidget,
		@Local ItemStack carried
	) {
		if (!VanillaXConfig.get().keyboardNavigation && (slotWidget != null || !carried.isEmpty())) {
			cir.setReturnValue(true);
		}
	}

	@Inject(
		method = "mouseClicked",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;keyPickItem:Lnet/minecraft/client/KeyMapping;"),
		cancellable = true
	)
	private void vanillax$stopAfterHandledSuperClick(
		MouseButtonEvent event,
		boolean doubleClick,
		CallbackInfoReturnable<Boolean> cir,
		@Local(ordinal = 1) boolean handled
	) {
		if (!VanillaXConfig.get().keyboardNavigation && handled) {
			this.vanillax$clearLegacyNonFocusableWidgets();
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "mouseClicked", at = @At("RETURN"), cancellable = true)
	private void vanillax$clearLegacyFocusAfterClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!VanillaXConfig.get().keyboardNavigation) {
			this.vanillax$clearLegacyNonFocusableWidgets();
			if (!cir.getReturnValueZ()) {
				cir.setReturnValue(true);
			}
		}
	}

	@Unique
	private void vanillax$clearLegacyNonFocusableWidgets() {
		GuiEventListener current = this.getFocused();
		if (current instanceof TabNavigationBar || (current instanceof RecipeBookComponent<?> && current.capturesInput())) {
			this.clearFocus();
			return;
		}

		ComponentPath path = this.getCurrentFocusPath();
		if (path != null && (path.leafComponent() instanceof EnchantmentOptionButton || path.leafComponent() instanceof IconRadioButton)) {
			this.clearFocus();
		}
	}
}
