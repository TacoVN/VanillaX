package com.vanillax;

import java.util.UUID;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ContainerPreviewController {
	public static final int CONTAINER_SLOTS = 27;
	private static final long SINGLEPLAYER_REFRESH_INTERVAL_MS = 100L;

	private static volatile @Nullable NonNullList<ItemStack> enderChestSnapshot;
	private static volatile @Nullable ClientPacketListener lastConnection;
	private static volatile boolean singleplayerRefreshPending;
	private static long lastSingleplayerRefreshMs;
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

	private static @Nullable NonNullList<ItemStack> snapshotSlots(int slotCount, IntFunction<ItemStack> slotGetter) {
		int limit = Math.min(CONTAINER_SLOTS, slotCount);
		boolean anyItem = false;
		for (int i = 0; i < limit; i++) {
			if (!slotGetter.apply(i).isEmpty()) {
				anyItem = true;
				break;
			}
		}
		if (!anyItem) {
			return null;
		}
		NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SLOTS, ItemStack.EMPTY);
		for (int i = 0; i < limit; i++) {
			items.set(i, slotGetter.apply(i).copy());
		}
		return items;
	}

	public static void syncOpenContainer(@Nullable Minecraft minecraft, @Nullable AbstractContainerScreen<?> screen) {
		if (minecraft == null) {
			return;
		}

		resetIfConnectionChanged(minecraft);
		if (screen instanceof ContainerScreen containerScreen && isEnderChestScreen(containerScreen)) {
			copyOpenEnderChest(containerScreen);
		}
	}

	public static @Nullable NonNullList<ItemStack> getEnderChestItems(@Nullable Minecraft minecraft) {
		if (minecraft == null) {
			return null;
		}

		resetIfConnectionChanged(minecraft);

		if (minecraft.gui != null
			&& minecraft.gui.screen() instanceof ContainerScreen containerScreen
			&& isEnderChestScreen(containerScreen)) {
			copyOpenEnderChest(containerScreen);
			return enderChestSnapshot;
		}

		IntegratedServer server = minecraft.getSingleplayerServer();
		if (server != null && server.isRunning() && minecraft.player != null) {
			requestSingleplayerRefresh(server, minecraft.player.getUUID(), lastConnection);
		}

		return enderChestSnapshot;
	}

	private static void requestSingleplayerRefresh(
		IntegratedServer server,
		UUID playerId,
		@Nullable ClientPacketListener expectedConnection
	) {
		long now = Util.getMillis();
		if (singleplayerRefreshPending
			|| (lastSingleplayerRefreshMs != 0L && now - lastSingleplayerRefreshMs < SINGLEPLAYER_REFRESH_INTERVAL_MS)) {
			return;
		}
		singleplayerRefreshPending = true;
		lastSingleplayerRefreshMs = now;
		server.execute(() -> {
			try {
				if (lastConnection != expectedConnection || server.getPlayerList() == null) {
					return;
				}
				ServerPlayer serverPlayer = server.getPlayerList().getPlayer(playerId);
				if (serverPlayer == null) {
					return;
				}
				PlayerEnderChestContainer inventory = serverPlayer.getEnderChestInventory();
				NonNullList<ItemStack> snapshot = snapshotSlots(inventory.getContainerSize(), inventory::getItem);
				if (lastConnection == expectedConnection) {
					enderChestSnapshot = snapshot;
				}
			} finally {
				singleplayerRefreshPending = false;
			}
		});
	}

	private static void resetIfConnectionChanged(Minecraft minecraft) {
		ClientPacketListener connection = minecraft.getConnection();
		if (connection != lastConnection) {
			lastConnection = connection;
			enderChestSnapshot = null;
			lastSingleplayerRefreshMs = 0L;
			singleplayerRefreshPending = false;
			clearPreviewBounds();
		}
	}

	private static boolean isEnderChestScreen(ContainerScreen screen) {
		return screen.getMenu().getRowCount() == 3 && isEnderChestTitle(screen.getTitle());
	}

	private static void copyOpenEnderChest(ContainerScreen screen) {
		enderChestSnapshot = snapshotSlots(CONTAINER_SLOTS, i -> screen.getMenu().getSlot(i).getItem());
		lastSingleplayerRefreshMs = Util.getMillis();
	}

	private static boolean isEnderChestTitle(@Nullable Component title) {
		return title != null
			&& title.getContents() instanceof TranslatableContents translatable
			&& "container.enderchest".equals(translatable.getKey());
	}
}
