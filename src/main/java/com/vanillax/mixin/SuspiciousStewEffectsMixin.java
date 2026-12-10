package com.vanillax.mixin;

import com.vanillax.VanillaXConfig;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SuspiciousStewEffects.class)
public class SuspiciousStewEffectsMixin {
	private static final int POSITIVE_COLOR = 0x1FFF1F;
	private static final int NEGATIVE_COLOR = 0xFF0B0B;

	@Shadow
	@Final
	private List<SuspiciousStewEffects.Entry> effects;

	@Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
	private void vanillax$showColoredStewEffects(
		Item.TooltipContext context,
		Consumer<Component> consumer,
		TooltipFlag flag,
		DataComponentGetter components,
		CallbackInfo info
	) {
		if (!VanillaXConfig.get().foodInfo) {
			return;
		}

		if (this.effects.isEmpty()) {
			consumer.accept(Component.translatable("effect.none").withStyle(ChatFormatting.GRAY));
			info.cancel();
			return;
		}

		for (SuspiciousStewEffects.Entry entry : this.effects) {
			MobEffectInstance instance = entry.createEffectInstance();
			Holder<MobEffect> mobEffect = instance.getEffect();
			MutableComponent line = PotionContents.getPotionDescription(mobEffect, instance.getAmplifier());

			if (!instance.endsWithin(20)) {
				line = Component.translatable(
					"potion.withDuration",
					line,
					MobEffectUtil.formatDuration(instance, 1.0F, context.tickRate())
				);
			}

			MobEffectCategory category = mobEffect.value().getCategory();
			if (category == MobEffectCategory.BENEFICIAL) {
				line = line.withColor(POSITIVE_COLOR);
			} else if (category == MobEffectCategory.HARMFUL) {
				line = line.withColor(NEGATIVE_COLOR);
			} else {
				line = line.withStyle(category.getTooltipFormatting());
			}

			consumer.accept(line);
		}

		info.cancel();
	}
}
