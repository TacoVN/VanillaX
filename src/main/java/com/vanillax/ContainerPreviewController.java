package com.vanillax;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ContainerPreviewController {
	public static final int CONTAINER_SLOTS = 27;

	private static final NonNullList<ItemStack> ENDER_CHEST_ITEMS = NonNullList.withSize(CONTAINER_SLOTS, ItemStack.EMPTY);
	private static @Nullable ClientPacketListener lastConnection;
	private static boolean enderChestSynced;
	private static @Nullable PreviewBounds lastPreviewBounds;

	public record PreviewBounds(AbstractContainerScreen<?> screen, int x, int y, int width, int height, float scale) {
	}

	private ContainerPreviewController() {
	}

	public static void recordPreviewBounds(AbstractContainerScreen<?> screen, int x, int y, int width, int height, float scale) {
		lastPreviewBounds = new PreviewBounds(screen, x, y, width, height, scale);
	}

	public static void clearPreviewBounds() {
		lastPreviewBounds = null;
	}

	public static @Nullable PreviewBounds activePreviewBounds(@Nullable Minecraft minecraft) {
		if (!VanillaXConfig.get().containerPreview
			|| minecraft == null
			|| minecraft.gui == null
			|| lastPreviewBounds == null
			|| minecraft.gui.screen() != lastPreviewBounds.screen()) {
			return null;
		}
		return lastPreviewBounds;
	}

	private static boolean hasAnyNonEmptyItem(NonNullList<ItemStack> items) {
		for (ItemStack item : items) {
			if (!item.isEmpty()) {
				return true;
			}
		}
		return false;
	}

	public static void syncOpenContainer(@Nullable Minecraft minecraft, @Nullable AbstractContainerScreen<?> screen) {
		if (minecraft == null) {
			return;
		}

		resetIfConnectionChanged(minecraft);
		if (!(screen instanceof ContainerScreen containerScreen)
			|| containerScreen.getMenu().getRowCount() != 3
			|| !isEnderChestTitle(screen.getTitle())) {
			return;
		}

		for (int i = 0; i < CONTAINER_SLOTS; i++) {
			ENDER_CHEST_ITEMS.set(i, containerScreen.getMenu().getSlot(i).getItem().copy());
		}
		enderChestSynced = true;
	}

	public static @Nullable NonNullList<ItemStack> getEnderChestItems(@Nullable Minecraft minecraft) {
		if (minecraft == null) {
			return null;
		}

		resetIfConnectionChanged(minecraft);

		IntegratedServer server = minecraft.getSingleplayerServer();
		if (server != null && server.getPlayerList() != null && minecraft.player != null) {
			ServerPlayer serverPlayer = server.getPlayerList().getPlayer(minecraft.player.getUUID());
			if (serverPlayer != null) {
				PlayerEnderChestContainer inventory = serverPlayer.getEnderChestInventory();
				int limit = Math.min(CONTAINER_SLOTS, inventory.getContainerSize());
				boolean anyItem = false;
				for (int i = 0; i < limit; i++) {
					if (!inventory.getItem(i).isEmpty()) {
						anyItem = true;
						break;
					}
				}
				if (!anyItem) {
					return null;
				}
				NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SLOTS, ItemStack.EMPTY);
				for (int i = 0; i < limit; i++) {
					items.set(i, inventory.getItem(i).copy());
				}
				return items;
			}
		}

		return (enderChestSynced && hasAnyNonEmptyItem(ENDER_CHEST_ITEMS)) ? ENDER_CHEST_ITEMS : null;
	}

	private static void resetIfConnectionChanged(Minecraft minecraft) {
		ClientPacketListener connection = minecraft.getConnection();
		if (connection != lastConnection) {
			lastConnection = connection;
			enderChestSynced = false;
			clearPreviewBounds();
			for (int i = 0; i < CONTAINER_SLOTS; i++) {
				ENDER_CHEST_ITEMS.set(i, ItemStack.EMPTY);
			}
		}
	}

	private static boolean isEnderChestTitle(@Nullable Component title) {
		return title != null
			&& title.getContents() instanceof TranslatableContents translatable
			&& "container.enderchest".equals(translatable.getKey());
	}
}
