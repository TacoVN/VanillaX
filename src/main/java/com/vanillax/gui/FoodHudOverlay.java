package com.vanillax.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;

public final class FoodHudOverlay {
	private static final int SATURATION_HIGHLIGHT = 0xFFFFDE21;
	private static final int SATURATION_SHADE = 0xFFC9A600;
	private static final long FLASH_PERIOD_MS = 1200L;
	private static final int MAX_REGEN_STEPS = 200;

	private static final Identifier FOOD_HALF_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_half_hunger");
	private static final Identifier FOOD_FULL_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_full_hunger");
	private static final Identifier FOOD_HALF_SPRITE = Identifier.withDefaultNamespace("hud/food_half");
	private static final Identifier FOOD_FULL_SPRITE = Identifier.withDefaultNamespace("hud/food_full");
	private static final Identifier HEART_FULL_SPRITE = Identifier.withDefaultNamespace("hud/heart/full");
	private static final Identifier HEART_HALF_SPRITE = Identifier.withDefaultNamespace("hud/heart/half");
	private static final Identifier HEART_HARDCORE_FULL_SPRITE = Identifier.withDefaultNamespace("hud/heart/hardcore_full");
	private static final Identifier HEART_HARDCORE_HALF_SPRITE = Identifier.withDefaultNamespace("hud/heart/hardcore_half");

	private static final byte[][] SATURATION_OUTLINE = {
		{0, 0, 4, 3, 0, 0, 0, 0, 0},
		{0, 4, 0, 0, 3, 0, 0, 0, 0},
		{4, 0, 0, 0, 0, 3, 0, 0, 0},
		{4, 0, 0, 0, 0, 0, 2, 0, 0},
		{0, 3, 0, 0, 0, 0, 2, 0, 0},
		{0, 0, 3, 0, 0, 0, 2, 0, 0},
		{0, 0, 0, 2, 2, 2, 0, 1, 1},
		{0, 0, 0, 0, 0, 0, 1, 0, 1},
		{0, 0, 0, 0, 0, 0, 1, 1, 0}
	};

	private static ItemStack lastFoodStack = ItemStack.EMPTY;
	private static long pulseStartMs;

	private FoodHudOverlay() {
	}

	public static void renderFoodOverlays(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, int @Nullable [] iconY) {
		FoodData foodData = player.getFoodData();
		int currentFood = foodData.getFoodLevel();
		float currentSaturation = Math.min(foodData.getSaturationLevel(), currentFood);

		if (currentSaturation > 0.0F) {
			drawSaturationOutline(graphics, 0.0F, currentSaturation, xRight, iconY, yLineBase, 1.0F);
		}

		HeldFood heldFood = findHeldFood(player);
		if (heldFood == null) {
			updatePulseTracking(ItemStack.EMPTY);
			return;
		}

		updatePulseTracking(heldFood.stack);
		float flashAlpha = computeFlashAlpha();
		if (flashAlpha <= 0.01F) {
			return;
		}

		int restoredFood = Math.min(20, currentFood + heldFood.properties.nutrition());
		if (restoredFood > currentFood) {
			boolean hungerEffect = player.hasEffect(MobEffects.HUNGER) || appliesHungerEffect(heldFood.stack);
			Identifier halfSprite = hungerEffect ? FOOD_HALF_HUNGER_SPRITE : FOOD_HALF_SPRITE;
			Identifier fullSprite = hungerEffect ? FOOD_FULL_HUNGER_SPRITE : FOOD_FULL_SPRITE;

			int startSlot = currentFood / 2;
			int endSlot = Math.min(9, (restoredFood - 1) / 2);
			for (int i = startSlot; i <= endSlot; i++) {
				int xo = xRight - i * 8 - 9;
				int yo = iconY != null && i < iconY.length ? iconY[i] : yLineBase;
				Identifier sprite = (i * 2 + 1 == restoredFood) ? halfSprite : fullSprite;
				graphics.blitSprite(GuiPipeline.TEXTURED, sprite, xo, yo, 9, 9, flashAlpha);
			}
		}

		float restoredSaturation = Math.min(currentSaturation + heldFood.properties.saturation(), restoredFood);
		if (restoredSaturation > currentSaturation) {
			drawSaturationOutline(graphics, currentSaturation, restoredSaturation, xRight, iconY, yLineBase, flashAlpha);
		}
	}

	public static void renderEstimatedHealth(
		GuiGraphicsExtractor graphics,
		Player player,
		int xLeft,
		float maxHealth,
		int currentHealth,
		int healthContainerCount,
		int @Nullable [] heartY
	) {
		if (heartY == null || player.getHealth() <= 0.0F || player.getHealth() >= maxHealth || currentHealth >= Mth.ceil(maxHealth)) {
			return;
		}

		HeldFood heldFood = findHeldFood(player);
		if (heldFood == null) {
			updatePulseTracking(ItemStack.EMPTY);
			return;
		}
		if (!isNaturalRegenEnabled(player)) {
			return;
		}

		float estimatedHealth = estimateHealth(player, heldFood.properties, maxHealth);
		int estimatedHalves = Math.min(healthContainerCount * 2, Mth.ceil(estimatedHealth));
		if (estimatedHalves <= currentHealth) {
			return;
		}

		updatePulseTracking(heldFood.stack);
		float flashAlpha = computeFlashAlpha();
		if (flashAlpha <= 0.01F) {
			return;
		}

		boolean isHardcore = player.level().getLevelData().isHardcore();
		Identifier fullSprite = isHardcore ? HEART_HARDCORE_FULL_SPRITE : HEART_FULL_SPRITE;
		Identifier halfSprite = isHardcore ? HEART_HARDCORE_HALF_SPRITE : HEART_HALF_SPRITE;

		int startContainer = currentHealth / 2;
		int endContainer = Math.min(healthContainerCount - 1, (estimatedHalves - 1) / 2);
		for (int containerIndex = startContainer; containerIndex <= endContainer; containerIndex++) {
			if (containerIndex < 0 || containerIndex >= heartY.length) {
				continue;
			}

			int xo = xLeft + (containerIndex % 10) * 8;
			int yo = heartY[containerIndex];
			Identifier sprite = (containerIndex * 2 + 1 == estimatedHalves) ? halfSprite : fullSprite;
			graphics.blitSprite(GuiPipeline.TEXTURED, sprite, xo, yo, 9, 9, flashAlpha);
		}
	}

	private static void drawSaturationOutline(
		GuiGraphicsExtractor graphics,
		float existingSaturation,
		float targetSaturation,
		int xRight,
		int @Nullable [] iconY,
		int yFallback,
		float alpha
	) {
		int highlight = applyColorAlpha(SATURATION_HIGHLIGHT, alpha);
		int shade = applyColorAlpha(SATURATION_SHADE, alpha);

		for (int i = 0; i < 10; i++) {
			float targetRemaining = targetSaturation - i * 2.0F;
			if (targetRemaining <= 0.0F) {
				break;
			}

			int targetStage = saturationStage(targetRemaining);
			float existingRemaining = existingSaturation - i * 2.0F;
			int existingStage = existingRemaining > 0.0F ? saturationStage(existingRemaining) : 0;
			if (targetStage <= existingStage) {
				continue;
			}

			int xo = xRight - i * 8 - 9;
			int yo = iconY != null && i < iconY.length ? iconY[i] : yFallback;
			for (int row = 0; row < SATURATION_OUTLINE.length; row++) {
				byte[] line = SATURATION_OUTLINE[row];
				int col = 0;
				while (col < line.length) {
					byte req = line[col];
					if (req <= existingStage || req > targetStage) {
						col++;
						continue;
					}

					int color = (row + col <= 5) ? highlight : shade;
					int start = col++;
					while (col < line.length) {
						byte nextReq = line[col];
						if (nextReq <= existingStage || nextReq > targetStage) {
							break;
						}
						int nextColor = (row + col <= 5) ? highlight : shade;
						if (nextColor != color) {
							break;
						}
						col++;
					}
					graphics.fill(xo + start, yo + row, xo + col, yo + row + 1, color);
				}
			}
		}
	}

	private static int saturationStage(float remaining) {
		if (remaining <= 0.5F) {
			return 1;
		}
		if (remaining <= 1.0F) {
			return 2;
		}
		if (remaining <= 1.5F) {
			return 3;
		}
		return 4;
	}

	private static float estimateHealth(Player player, FoodProperties foodProps, float maxHealth) {
		FoodData foodData = player.getFoodData();
		float health = player.getHealth();
		int food = Math.min(20, foodData.getFoodLevel() + foodProps.nutrition());
		float saturation = Math.min(foodData.getSaturationLevel() + foodProps.saturation(), food);

		float drain = 0.0F;
		Difficulty difficulty = player.level().getDifficulty();

		for (int step = 0; step < MAX_REGEN_STEPS && health < maxHealth; step++) {
			while (drain > 4.0F) {
				drain -= 4.0F;
				if (saturation > 0.0F) {
					saturation = Math.max(saturation - 1.0F, 0.0F);
				} else if (difficulty != Difficulty.PEACEFUL) {
					food = Math.max(food - 1, 0);
				}
			}

			if (food >= 20 && saturation > 0.0F) {
				float saturationSpent = Math.min(saturation, 6.0F);
				health = Math.min(maxHealth, health + saturationSpent / 6.0F);
				drain += saturationSpent;
			} else if (food >= 18) {
				health = Math.min(maxHealth, health + 1.0F);
				drain += 6.0F;
			} else {
				break;
			}
		}

		return health;
	}

	private static boolean appliesHungerEffect(ItemStack stack) {
		Consumable consumable = stack.get(DataComponents.CONSUMABLE);
		if (consumable == null) {
			return false;
		}
		for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
			if (consumeEffect instanceof ApplyStatusEffectsConsumeEffect statusEffects && statusEffects.probability() > 0.0F) {
				for (MobEffectInstance effect : statusEffects.effects()) {
					if (effect.is(MobEffects.HUNGER)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static boolean isNaturalRegenEnabled(Player player) {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		if (server != null && server.getPlayerList() != null) {
			ServerPlayer serverPlayer = server.getPlayerList().getPlayer(player.getUUID());
			if (serverPlayer != null && serverPlayer.level() != null) {
				return serverPlayer.level().getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION);
			}
		}
		return true;
	}

	private static @Nullable HeldFood findHeldFood(Player player) {
		HeldFood main = checkFoodStack(player, player.getMainHandItem());
		return main != null ? main : checkFoodStack(player, player.getOffhandItem());
	}

	private static @Nullable HeldFood checkFoodStack(Player player, ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		FoodProperties food = stack.get(DataComponents.FOOD);
		if (food == null) {
			return null;
		}
		if (!food.canAlwaysEat() && !player.getFoodData().needsFood()) {
			return null;
		}
		if (food.nutrition() <= 0 && food.saturation() <= 0.0F) {
			return null;
		}
		return new HeldFood(stack, food);
	}

	private static void updatePulseTracking(ItemStack stack) {
		if (stack.isEmpty()) {
			if (!lastFoodStack.isEmpty()) {
				lastFoodStack = ItemStack.EMPTY;
				pulseStartMs = 0L;
			}
			return;
		}

		if (lastFoodStack.isEmpty() || !ItemStack.isSameItemSameComponents(lastFoodStack, stack)) {
			lastFoodStack = stack.copy();
			pulseStartMs = Util.getMillis();
		}
	}

	private static float computeFlashAlpha() {
		long elapsed = Math.max(0L, Util.getMillis() - pulseStartMs);
		float phase = (float) (elapsed % FLASH_PERIOD_MS) / (float) FLASH_PERIOD_MS;
		return 0.5F - 0.5F * Mth.cos(phase * Mth.TWO_PI);
	}

	private static int applyColorAlpha(int color, float alpha) {
		if (alpha >= 1.0F) {
			return color;
		}
		if (alpha <= 0.0F) {
			return color & 0x00FFFFFF;
		}
		int a = Math.round(((color >>> 24) & 0xFF) * alpha);
		return (a << 24) | (color & 0x00FFFFFF);
	}

	public static int[] ensureCapacity(int @Nullable [] existing, int size) {
		int targetSize = Math.max(0, size);
		if (existing == null || existing.length < targetSize) {
			return new int[targetSize];
		}
		return existing;
	}

	private record HeldFood(ItemStack stack, FoodProperties properties) {
	}
}
