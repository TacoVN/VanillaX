package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Shadow
	@Final
	@Mutable
	private LivingEntity.SwingState swingState;

	@Inject(
		method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z",
		at = @At("HEAD")
	)
	private void vanillax$allowFollowUpSwingAfterStab(
		InteractionHand hand, SwingAnimation animation, boolean sendToSwingingEntity, CallbackInfoReturnable<Boolean> info
	) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.level().isClientSide() || !VanillaXConfig.get().jabAnimationFix) {
			return;
		}

		LivingEntity.SwingDescription current = self.getCurrentSwing();
		if (current != null
			&& current.animation().type() == SwingAnimationType.STAB
			&& animation.type() != SwingAnimationType.STAB) {
			this.swingState = new LivingEntity.SwingState();
		}
	}

	@Inject(method = "baseTick", at = @At("TAIL"))
	private void vanillax$clearStabOnNonSpearItem(CallbackInfo info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.level().isClientSide() || !VanillaXConfig.get().jabAnimationFix) {
			return;
		}

		LivingEntity.SwingDescription current = self.getCurrentSwing();
		if (current == null
			|| current.animation().type() != SwingAnimationType.STAB
			|| self.getItemInHand(current.hand()).getAttackAnimation().type() == SwingAnimationType.STAB) {
			return;
		}

		// Keep the first-person SwingState intact while the swapped Spear is still lowering so the item
		// does not snap upright; FirstPersonHandsAndItemsRendererMixin suppresses the STAB render pass.
		if (!(self instanceof LocalPlayer) || Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON) {
			this.swingState = new LivingEntity.SwingState();
		}
	}
}
