package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwingAnimationType;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {
	/**
	 * Vanilla throws the held item far in front of the camera during a Riptide spin attack, which hides
	 * the whole view behind the item model. Treating the spin flag as false in the first-person item pass
	 * keeps every item in its normal position while third-person keeps the vanilla spin.
	 */
	@WrapOperation(
		method = "submitArmWithItem",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isAutoSpinAttack:Z",
			opcode = Opcodes.GETFIELD
		)
	)
	private boolean vanillax$hideSpinAttack(AvatarRenderState avatar, Operation<Boolean> original) {
		return !VanillaXConfig.get().riptideFix && original.call(avatar);
	}

	@WrapOperation(
		method = "submitArmWithItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V",
			ordinal = 1
		)
	)
	private void vanillax$applyHeldItemSettings(
		ItemStackRenderState state,
		PoseStack poseStack,
		SubmitNodeCollector collector,
		int lightCoords,
		int overlayCoords,
		int outlineColor,
		Operation<Void> original,
		@Local(argsOnly = true) ItemStack itemStack
	) {
		VanillaXConfig config = VanillaXConfig.get();

		if (itemStack.is(Items.SHIELD)) {
			if (config.shieldHeight == 100) {
				original.call(state, poseStack, collector, lightCoords, overlayCoords, outlineColor);
				return;
			}

			poseStack.pushPose();

			try {
				poseStack.translate(0.0F, config.shieldHeightOffset(), 0.0F);
				original.call(state, poseStack, collector, lightCoords, overlayCoords, outlineColor);
			} finally {
				poseStack.popPose();
			}
			return;
		}

		if (!itemStack.is(Items.TOTEM_OF_UNDYING) || config.totemScale == 100) {
			original.call(state, poseStack, collector, lightCoords, overlayCoords, outlineColor);
			return;
		}
		if (config.totemScale == 0) {
			return;
		}

		float scale = config.totemScaleFactor();
		poseStack.pushPose();

		try {
			poseStack.scale(scale, scale, scale);
			original.call(state, poseStack, collector, lightCoords, overlayCoords, outlineColor);
		} finally {
			poseStack.popPose();
		}
	}

	@WrapOperation(
		method = "submitArmWithItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;applyItemSwingAnimation(Lnet/minecraft/world/InteractionHand;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/LivingEntity$SwingDescription;ILnet/minecraft/world/entity/HumanoidArm;)V"
		)
	)
	private void vanillax$guardFirstPersonSpearAttack(
		FirstPersonHandsAndItemsRenderer instance,
		InteractionHand hand,
		float attack,
		PoseStack poseStack,
		LivingEntity.SwingDescription swingDescription,
		int invert,
		HumanoidArm arm,
		Operation<Void> original,
		@Local(argsOnly = true) ItemStack itemStack
	) {
		if (VanillaXConfig.get().jabAnimationFix
			&& swingDescription != null
			&& swingDescription.animation().type() == SwingAnimationType.STAB
			&& itemStack.getAttackAnimation().type() != SwingAnimationType.STAB) {
			return;
		}
		original.call(instance, hand, attack, poseStack, swingDescription, invert, arm);
	}

	@WrapOperation(
		method = "submitArmWithItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFLnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V"
		)
	)
	private void vanillax$suppressStabSwingOnEmptyHand(
		FirstPersonHandsAndItemsRenderer instance,
		PoseStack poseStack,
		SubmitNodeCollector collector,
		int lightCoords,
		float inverseArmHeight,
		float attackValue,
		InteractionHand hand,
		HumanoidArm arm,
		PlayerRenderState playerState,
		Operation<Void> original
	) {
		AvatarRenderState avatar = playerState.avatarRenderState;
		if (VanillaXConfig.get().jabAnimationFix
			&& avatar != null
			&& avatar.currentSwing != null
			&& avatar.currentSwing.animation().type() == SwingAnimationType.STAB) {
			attackValue = 0.0F;
		}
		original.call(instance, poseStack, collector, lightCoords, inverseArmHeight, attackValue, hand, arm, playerState);
	}
}
