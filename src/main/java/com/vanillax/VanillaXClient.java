package com.vanillax;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class VanillaXClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		VanillaXConfig.load();
	}

	public static boolean isLegacyContainerNavigation() {
		return isLegacyContainerNavigation(Minecraft.getInstance());
	}

	public static boolean isLegacyContainerNavigation(Minecraft minecraft) {
		return !VanillaXConfig.get().keyboardNavigation
			&& minecraft != null
			&& minecraft.gui != null
			&& minecraft.gui.screen() instanceof AbstractContainerScreen<?>;
	}

	public static boolean isLegacyInGameNavigation() {
		return isLegacyInGameNavigation(Minecraft.getInstance());
	}

	public static boolean isLegacyInGameNavigation(Minecraft minecraft) {
		return !VanillaXConfig.get().keyboardNavigation
			&& minecraft != null
			&& minecraft.level != null;
	}
}
