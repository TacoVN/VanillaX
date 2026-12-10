package com.vanillax.gui;

import com.vanillax.ContainerPreviewController;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CopperChestBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.jspecify.annotations.Nullable;

public final class ContainerPreviewRenderer {
	private static final Identifier CONTAINER_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/shulker_box.png");
	private static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_back");
	private static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_front");
	private static final int MAX_PANEL_WIDTH = 176;
	private static final int BORDER = 7;
	private static final int TOP_HEIGHT = 17;
	private static final int SLOT_SIZE = 18;
	private static final int BOTTOM_HEIGHT = 7;
	private static final int MARGIN = 4;
	private static final int MAX_BUNDLE_SLOTS = 64;

	private static final int DEFAULT_SHULKER_TINT = 0xFFA87CA8;
	private static final int ENDER_CHEST_TINT = 0xFF3E6366;
	private static final int DARK_TEXT_COLOR = 0xFF404040;
	private static final int LIGHT_TEXT_COLOR = 0xFFF2F2F2;

	private record ContainerData(
		Component title,
		int tintColor,
		int columns,
		int rows,
		int selectedSlot,
		NonNullList<ItemStack> items
	) {
	}

	private record BlockContainerSpec(int columns, int rows, int slotCount, int tintColor) {
	}

	private record PendingPreview(ContainerData data, int mouseX, int mouseY) {
	}

	private static @Nullable PendingPreview pendingPreview;

	private ContainerPreviewRenderer() {
	}

	public static void clearPendingPreview() {
		pendingPreview = null;
	}

	public static boolean tryCapturePendingPreview(@Nullable Minecraft minecraft, ItemStack targetItem, int mouseX, int mouseY) {
		ContainerData data = resolveData(minecraft, targetItem);
		if (data == null) {
			return false;
		}
		pendingPreview = new PendingPreview(data, mouseX, mouseY);
		return true;
	}

	private static @Nullable ContainerData resolveData(@Nullable Minecraft minecraft, ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}

		if (stack.is(Items.ENDER_CHEST)) {
			NonNullList<ItemStack> items = ContainerPreviewController.getEnderChestItems(minecraft);
			if (items == null) {
				return null;
			}
			return new ContainerData(
				stack.getHoverName(),
				ENDER_CHEST_TINT,
				9,
				3,
				-1,
				items
			);
		}

		if (stack.getItem() instanceof BlockItem blockItem) {
			ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
			if (contents == null || !contents.nonEmptyItems().iterator().hasNext()) {
				return null;
			}

			Block block = blockItem.getBlock();
			if (block instanceof ShulkerBoxBlock shulker) {
				NonNullList<ItemStack> items = NonNullList.withSize(ContainerPreviewController.CONTAINER_SLOTS, ItemStack.EMPTY);
				contents.copyInto(items);
				return new ContainerData(
					stack.getHoverName(),
					shulkerTint(shulker.getColor()),
					9,
					3,
					-1,
					items
				);
			}

			BlockContainerSpec spec = resolveBlockContainer(block);
			if (spec != null) {
				NonNullList<ItemStack> items = NonNullList.withSize(spec.slotCount(), ItemStack.EMPTY);
				contents.copyInto(items);
				return new ContainerData(
					stack.getHoverName(),
					spec.tintColor(),
					spec.columns(),
					spec.rows(),
					-1,
					items
				);
			}
		}

		if (stack.getItem() instanceof BundleItem) {
			BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
			if (contents == null || contents.isEmpty()) {
				return null;
			}
			List<ItemStack> copied = contents.itemCopies().limit(MAX_BUNDLE_SLOTS).toList();
			int columns = 8;
			int rows = Math.clamp((copied.size() + columns - 1) / columns, 1, 8);
			NonNullList<ItemStack> items = NonNullList.withSize(columns * rows, ItemStack.EMPTY);
			for (int i = 0; i < copied.size() && i < items.size(); i++) {
				items.set(i, copied.get(i));
			}
			int selected = contents.getSelectedItemIndex();
			int selectedSlot = (selected >= 0 && selected < copied.size()) ? selected : -1;
			return new ContainerData(
				stack.getHoverName(),
				bundleTint(stack.getItem()),
				columns,
				rows,
				selectedSlot,
				items
			);
		}

		return null;
	}

	public static void renderPendingPreview(
		GuiGraphicsExtractor graphics,
		Font font,
		@Nullable Minecraft minecraft,
		AbstractContainerScreen<?> screen
	) {
		PendingPreview pending = pendingPreview;
		pendingPreview = null;
		if (pending == null) {
			return;
		}

		ContainerData data = pending.data();
		int panelWidth = computePanelWidth(font, data.title(), data.columns());
		int panelHeight = computePanelHeight(data.rows());
		int x = computeTooltipX(graphics.guiWidth(), panelWidth, pending.mouseX());
		int y = computeTooltipY(graphics.guiHeight(), panelHeight, pending.mouseY());
		if (minecraft != null) {
			ContainerPreviewController.recordPreviewBounds(screen, x, y, panelWidth, panelHeight, minecraft.getWindow().getGuiScale());
		}

		graphics.nextStratum();
		drawPanelBackground(graphics, x, y, panelWidth, data.columns(), data.rows(), data.tintColor());

		graphics.enableScissor(x + 8, y + 4, x + panelWidth - 8, y + TOP_HEIGHT);
		graphics.text(font, data.title(), x + 8, y + 6, textColorForTint(data.tintColor()), false);
		graphics.disableScissor();

		int gridX = x + computeGridOffsetX(panelWidth, data.columns());
		int gridY = y + TOP_HEIGHT;
		NonNullList<ItemStack> items = data.items();
		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			boolean selected = (i == data.selectedSlot());
			if (!stack.isEmpty() || selected) {
				int col = i % data.columns();
				int row = i / data.columns();
				int slotX = gridX + col * SLOT_SIZE + 1;
				int slotY = gridY + row * SLOT_SIZE + 1;
				if (selected) {
					graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_HIGHLIGHT_BACK_SPRITE, slotX - 4, slotY - 4, 24, 24);
				}
				if (!stack.isEmpty()) {
					graphics.item(stack, slotX, slotY);
					graphics.itemDecorations(font, stack, slotX, slotY);
				}
				if (selected) {
					graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_HIGHLIGHT_FRONT_SPRITE, slotX - 4, slotY - 4, 24, 24);
				}
			}
		}
	}

	private static int computePanelWidth(Font font, Component title, int columns) {
		int minWidth = BORDER * 2 + columns * SLOT_SIZE;
		return Math.min(MAX_PANEL_WIDTH, Math.max(minWidth, font.width(title) + 16));
	}

	private static int computePanelHeight(int rows) {
		return TOP_HEIGHT + rows * SLOT_SIZE + BOTTOM_HEIGHT;
	}

	private static int computeGridOffsetX(int panelWidth, int columns) {
		int innerWidth = panelWidth - BORDER * 2;
		return BORDER + Math.max(0, (innerWidth - columns * SLOT_SIZE) / 2);
	}

	private static int textColorForTint(int tintColor) {
		int r = (tintColor >>> 16) & 0xFF;
		int g = (tintColor >>> 8) & 0xFF;
		int b = tintColor & 0xFF;
		double luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
		return luminance >= 0.55 ? DARK_TEXT_COLOR : LIGHT_TEXT_COLOR;
	}

	private static void drawPanelBackground(
		GuiGraphicsExtractor graphics,
		int x,
		int y,
		int panelWidth,
		int columns,
		int rows,
		int tintColor
	) {
		int innerWidth = panelWidth - BORDER * 2;
		int rightEdgeX = x + panelWidth - BORDER;

		// Top bar
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x, y, 0.0F, 0.0F, BORDER, TOP_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x + BORDER, y, 7.0F, 0.0F, innerWidth, TOP_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, rightEdgeX, y, 169.0F, 0.0F, BORDER, TOP_HEIGHT, 256, 256, tintColor);

		// Side borders & flat interior fill per row
		for (int row = 0; row < rows; row++) {
			int rowY = y + TOP_HEIGHT + row * SLOT_SIZE;
			graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x, rowY, 0.0F, 17.0F, BORDER, SLOT_SIZE, 256, 256, tintColor);
			graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x + BORDER, rowY, 7.0F, 71.0F, innerWidth, 9, 256, 256, tintColor);
			graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x + BORDER, rowY + 9, 7.0F, 71.0F, innerWidth, 9, 256, 256, tintColor);
			graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, rightEdgeX, rowY, 169.0F, 17.0F, BORDER, SLOT_SIZE, 256, 256, tintColor);
		}

		// Bottom bar
		int bottomY = y + TOP_HEIGHT + rows * SLOT_SIZE;
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x, bottomY, 0.0F, 159.0F, BORDER, BOTTOM_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x + BORDER, bottomY, 7.0F, 159.0F, innerWidth, BOTTOM_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, rightEdgeX, bottomY, 169.0F, 159.0F, BORDER, BOTTOM_HEIGHT, 256, 256, tintColor);

		// Slot bevel backgrounds (centered grid)
		int gridX = x + computeGridOffsetX(panelWidth, columns);
		int gridY = y + TOP_HEIGHT;
		for (int row = 0; row < rows; row++) {
			for (int col = 0; col < columns; col++) {
				int frameX = gridX + col * SLOT_SIZE;
				int frameY = gridY + row * SLOT_SIZE;
				graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, frameX, frameY, 7.0F, 17.0F, SLOT_SIZE, SLOT_SIZE, 256, 256, tintColor);
			}
		}
	}

	private static int computeTooltipX(int guiWidth, int panelWidth, int mouseX) {
		int x = mouseX + 12;
		if (x + panelWidth > guiWidth - MARGIN) {
			x = mouseX - 12 - panelWidth;
		}
		return Math.clamp(x, MARGIN, Math.max(MARGIN, guiWidth - panelWidth - MARGIN));
	}

	private static int computeTooltipY(int guiHeight, int panelHeight, int mouseY) {
		return Math.clamp(mouseY - 12, MARGIN, Math.max(MARGIN, guiHeight - panelHeight - MARGIN));
	}

	private static @Nullable BlockContainerSpec resolveBlockContainer(Block block) {
		if (block instanceof CopperChestBlock copper) {
			int tint = switch (copper.getState()) {
				case UNAFFECTED -> 0xFFA75C44;
				case EXPOSED -> 0xFF916F5E;
				case WEATHERED -> 0xFF618560;
				case OXIDIZED -> 0xFF498C75;
			};
			return new BlockContainerSpec(9, 3, 27, tint);
		}
		if (block == Blocks.TRAPPED_CHEST) {
			return new BlockContainerSpec(9, 3, 27, 0xFF7D4B34);
		}
		if (block == Blocks.CHEST) {
			return new BlockContainerSpec(9, 3, 27, 0xFF694E23);
		}
		if (block == Blocks.BARREL) {
			return new BlockContainerSpec(9, 3, 27, 0xFF6C5132);
		}
		if (block == Blocks.DISPENSER || block == Blocks.DROPPER) {
			return new BlockContainerSpec(3, 3, 9, 0xFF7A7A7A);
		}
		if (block == Blocks.CRAFTER) {
			return new BlockContainerSpec(3, 3, 9, 0xFF706364);
		}
		if (block == Blocks.HOPPER) {
			return new BlockContainerSpec(5, 1, 5, 0xFF434244);
		}
		if (block == Blocks.BREWING_STAND) {
			return new BlockContainerSpec(5, 1, 5, 0xFF7A6551);
		}
		if (block == Blocks.FURNACE) {
			return new BlockContainerSpec(3, 1, 3, 0xFF5C5B5B);
		}
		if (block == Blocks.BLAST_FURNACE) {
			return new BlockContainerSpec(3, 1, 3, 0xFF6C6C6B);
		}
		if (block == Blocks.SMOKER) {
			return new BlockContainerSpec(3, 1, 3, 0xFF584B3A);
		}
		if (block == Blocks.CHISELED_BOOKSHELF) {
			return new BlockContainerSpec(6, 1, 6, 0xFF795E46);
		}
		if (block instanceof ShelfBlock) {
			return new BlockContainerSpec(3, 1, 3, shelfTint(block));
		}
		if (block == Blocks.CAMPFIRE) {
			return new BlockContainerSpec(4, 1, 4, 0xFF4F4B44);
		}
		if (block == Blocks.SOUL_CAMPFIRE) {
			return new BlockContainerSpec(4, 1, 4, 0xFF3B7F82);
		}
		if (block == Blocks.DECORATED_POT) {
			return new BlockContainerSpec(1, 1, 1, 0xFF82493B);
		}
		return null;
	}

	private static int shelfTint(Block block) {
		if (block == Blocks.SPRUCE_SHELF) {
			return 0xFF685330;
		}
		if (block == Blocks.BIRCH_SHELF) {
			return 0xFFAF9C6A;
		}
		if (block == Blocks.JUNGLE_SHELF) {
			return 0xFF9C7A4A;
		}
		if (block == Blocks.ACACIA_SHELF) {
			return 0xFF9C5636;
		}
		if (block == Blocks.DARK_OAK_SHELF) {
			return 0xFF423321;
		}
		if (block == Blocks.MANGROVE_SHELF) {
			return 0xFF6D2D2A;
		}
		if (block == Blocks.CHERRY_SHELF) {
			return 0xFFCB8281;
		}
		if (block == Blocks.PALE_OAK_SHELF) {
			return 0xFFE4D9D8;
		}
		if (block == Blocks.BAMBOO_SHELF) {
			return 0xFFB6A44C;
		}
		if (block == Blocks.CRIMSON_SHELF) {
			return 0xFF813453;
		}
		if (block == Blocks.WARPED_SHELF) {
			return 0xFF338D86;
		}
		if (block == Blocks.POPLAR_SHELF) {
			return 0xFF94877E;
		}
		return 0xFF917343;
	}

	private static int bundleTint(Item item) {
		if (item == Items.DYED_BUNDLE.white()) {
			return 0xFFBDC2BE;
		}
		if (item == Items.DYED_BUNDLE.orange()) {
			return 0xFFCC711F;
		}
		if (item == Items.DYED_BUNDLE.magenta()) {
			return 0xFFA73E94;
		}
		if (item == Items.DYED_BUNDLE.lightBlue()) {
			return 0xFF3A8CB6;
		}
		if (item == Items.DYED_BUNDLE.yellow()) {
			return 0xFFCD9627;
		}
		if (item == Items.DYED_BUNDLE.lime()) {
			return 0xFF76AD2A;
		}
		if (item == Items.DYED_BUNDLE.pink()) {
			return 0xFFD77A94;
		}
		if (item == Items.DYED_BUNDLE.gray()) {
			return 0xFF5E6968;
		}
		if (item == Items.DYED_BUNDLE.lightGray()) {
			return 0xFF878277;
		}
		if (item == Items.DYED_BUNDLE.cyan()) {
			return 0xFF1E8D89;
		}
		if (item == Items.DYED_BUNDLE.purple()) {
			return 0xFF7D2DA9;
		}
		if (item == Items.DYED_BUNDLE.blue()) {
			return 0xFF495EA6;
		}
		if (item == Items.DYED_BUNDLE.brown()) {
			return 0xFFA46D44;
		}
		if (item == Items.DYED_BUNDLE.green()) {
			return 0xFF627C1A;
		}
		if (item == Items.DYED_BUNDLE.red()) {
			return 0xFFAA3228;
		}
		if (item == Items.DYED_BUNDLE.black()) {
			return 0xFF36313F;
		}
		return 0xFF804929;
	}

	private static int shulkerTint(@Nullable DyeColor color) {
		if (color == null) {
			return DEFAULT_SHULKER_TINT;
		}
		return switch (color) {
			case WHITE -> 0xFFF0F4F4;
			case ORANGE -> 0xFFF58E3D;
			case MAGENTA -> 0xFFC95CC0;
			case LIGHT_BLUE -> 0xFF5BC2EB;
			case YELLOW -> 0xFFFCD24F;
			case LIME -> 0xFF88CC3E;
			case PINK -> 0xFFF29AB8;
			case GRAY -> 0xFF6A7075;
			case LIGHT_GRAY -> 0xFFA9A9A1;
			case CYAN -> 0xFF349BA8;
			case PURPLE -> 0xFF8B47BF;
			case BLUE -> 0xFF5358B8;
			case BROWN -> 0xFF8F6240;
			case GREEN -> 0xFF728A3C;
			case RED -> 0xFFB84442;
			case BLACK -> 0xFF4C4C55;
		};
	}
}
