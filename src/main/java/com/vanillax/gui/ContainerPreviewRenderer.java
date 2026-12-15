package com.vanillax.gui;

import com.vanillax.ContainerPreviewController;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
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
	private static final int DEFAULT_SHELF_TINT = 0xFF917343;
	private static final int DEFAULT_BUNDLE_TINT = 0xFF804929;
	private static final int ENDER_CHEST_TINT = 0xFF3E6366;
	private static final int DARK_TEXT_COLOR = 0xFF404040;
	private static final int LIGHT_TEXT_COLOR = 0xFFF2F2F2;

	private static final Map<Block, BlockContainerSpec> BLOCK_CONTAINERS = Map.ofEntries(
		Map.entry(Blocks.TRAPPED_CHEST, new BlockContainerSpec(9, 3, 27, 0xFF7D4B34)),
		Map.entry(Blocks.CHEST, new BlockContainerSpec(9, 3, 27, 0xFF694E23)),
		Map.entry(Blocks.BARREL, new BlockContainerSpec(9, 3, 27, 0xFF6C5132)),
		Map.entry(Blocks.DISPENSER, new BlockContainerSpec(3, 3, 9, 0xFF7A7A7A)),
		Map.entry(Blocks.DROPPER, new BlockContainerSpec(3, 3, 9, 0xFF7A7A7A)),
		Map.entry(Blocks.CRAFTER, new BlockContainerSpec(3, 3, 9, 0xFF706364)),
		Map.entry(Blocks.HOPPER, new BlockContainerSpec(5, 1, 5, 0xFF434244)),
		Map.entry(Blocks.BREWING_STAND, new BlockContainerSpec(5, 1, 5, 0xFF7A6551)),
		Map.entry(Blocks.FURNACE, new BlockContainerSpec(3, 1, 3, 0xFF5C5B5B)),
		Map.entry(Blocks.BLAST_FURNACE, new BlockContainerSpec(3, 1, 3, 0xFF6C6C6B)),
		Map.entry(Blocks.SMOKER, new BlockContainerSpec(3, 1, 3, 0xFF584B3A)),
		Map.entry(Blocks.CHISELED_BOOKSHELF, new BlockContainerSpec(6, 1, 6, 0xFF795E46)),
		Map.entry(Blocks.CAMPFIRE, new BlockContainerSpec(4, 1, 4, 0xFF4F4B44)),
		Map.entry(Blocks.SOUL_CAMPFIRE, new BlockContainerSpec(4, 1, 4, 0xFF3B7F82)),
		Map.entry(Blocks.DECORATED_POT, new BlockContainerSpec(1, 1, 1, 0xFF82493B)),
		Map.entry(Blocks.OAK_SHELF, new BlockContainerSpec(3, 1, 3, DEFAULT_SHELF_TINT)),
		Map.entry(Blocks.SPRUCE_SHELF, new BlockContainerSpec(3, 1, 3, 0xFF685330)),
		Map.entry(Blocks.BIRCH_SHELF, new BlockContainerSpec(3, 1, 3, 0xFFAF9C6A)),
		Map.entry(Blocks.JUNGLE_SHELF, new BlockContainerSpec(3, 1, 3, 0xFF9C7A4A)),
		Map.entry(Blocks.ACACIA_SHELF, new BlockContainerSpec(3, 1, 3, 0xFF9C5636)),
		Map.entry(Blocks.DARK_OAK_SHELF, new BlockContainerSpec(3, 1, 3, 0xFF423321)),
		Map.entry(Blocks.MANGROVE_SHELF, new BlockContainerSpec(3, 1, 3, 0xFF6D2D2A)),
		Map.entry(Blocks.CHERRY_SHELF, new BlockContainerSpec(3, 1, 3, 0xFFCB8281)),
		Map.entry(Blocks.PALE_OAK_SHELF, new BlockContainerSpec(3, 1, 3, 0xFFE4D9D8)),
		Map.entry(Blocks.BAMBOO_SHELF, new BlockContainerSpec(3, 1, 3, 0xFFB6A44C)),
		Map.entry(Blocks.CRIMSON_SHELF, new BlockContainerSpec(3, 1, 3, 0xFF813453)),
		Map.entry(Blocks.WARPED_SHELF, new BlockContainerSpec(3, 1, 3, 0xFF338D86)),
		Map.entry(Blocks.POPLAR_SHELF, new BlockContainerSpec(3, 1, 3, 0xFF94877E))
	);

	private static final Map<Item, Integer> BUNDLE_TINTS = Map.ofEntries(
		Map.entry(Items.DYED_BUNDLE.white(), 0xFFBDC2BE),
		Map.entry(Items.DYED_BUNDLE.orange(), 0xFFCC711F),
		Map.entry(Items.DYED_BUNDLE.magenta(), 0xFFA73E94),
		Map.entry(Items.DYED_BUNDLE.lightBlue(), 0xFF3A8CB6),
		Map.entry(Items.DYED_BUNDLE.yellow(), 0xFFCD9627),
		Map.entry(Items.DYED_BUNDLE.lime(), 0xFF76AD2A),
		Map.entry(Items.DYED_BUNDLE.pink(), 0xFFD77A94),
		Map.entry(Items.DYED_BUNDLE.gray(), 0xFF5E6968),
		Map.entry(Items.DYED_BUNDLE.lightGray(), 0xFF878277),
		Map.entry(Items.DYED_BUNDLE.cyan(), 0xFF1E8D89),
		Map.entry(Items.DYED_BUNDLE.purple(), 0xFF7D2DA9),
		Map.entry(Items.DYED_BUNDLE.blue(), 0xFF495EA6),
		Map.entry(Items.DYED_BUNDLE.brown(), 0xFFA46D44),
		Map.entry(Items.DYED_BUNDLE.green(), 0xFF627C1A),
		Map.entry(Items.DYED_BUNDLE.red(), 0xFFAA3228),
		Map.entry(Items.DYED_BUNDLE.black(), 0xFF36313F)
	);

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
		int gridX = x + computeGridOffsetX(panelWidth, columns);
		int gridWidth = columns * SLOT_SIZE;
		int leftPad = gridX - (x + BORDER);
		int rightStartX = gridX + gridWidth;
		int rightPad = rightEdgeX - rightStartX;

		// Top bar
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x, y, 0.0F, 0.0F, BORDER, TOP_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x + BORDER, y, 7.0F, 0.0F, innerWidth, TOP_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, rightEdgeX, y, 169.0F, 0.0F, BORDER, TOP_HEIGHT, 256, 256, tintColor);

		// Side borders & centered slot grid (blitted in chunks up to 3 rows using the exact 9x3 grid in shulker_box.png)
		for (int row = 0; row < rows; row += 3) {
			int chunkRows = Math.min(3, rows - row);
			int chunkY = y + TOP_HEIGHT + row * SLOT_SIZE;
			int chunkHeight = chunkRows * SLOT_SIZE;
			graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x, chunkY, 0.0F, 17.0F, BORDER, chunkHeight, 256, 256, tintColor);
			graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, gridX, chunkY, 7.0F, 17.0F, gridWidth, chunkHeight, 256, 256, tintColor);
			graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, rightEdgeX, chunkY, 169.0F, 17.0F, BORDER, chunkHeight, 256, 256, tintColor);
		}

		// Flat interior side padding when the title makes the panel wider than the slot grid
		if (leftPad > 0 || rightPad > 0) {
			for (int row = 0; row < rows; row++) {
				int rowY = y + TOP_HEIGHT + row * SLOT_SIZE;
				if (leftPad > 0) {
					graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x + BORDER, rowY, 7.0F, 71.0F, leftPad, 9, 256, 256, tintColor);
					graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x + BORDER, rowY + 9, 7.0F, 71.0F, leftPad, 9, 256, 256, tintColor);
				}
				if (rightPad > 0) {
					graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, rightStartX, rowY, 7.0F, 71.0F, rightPad, 9, 256, 256, tintColor);
					graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, rightStartX, rowY + 9, 7.0F, 71.0F, rightPad, 9, 256, 256, tintColor);
				}
			}
		}

		// Bottom bar
		int bottomY = y + TOP_HEIGHT + rows * SLOT_SIZE;
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x, bottomY, 0.0F, 159.0F, BORDER, BOTTOM_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x + BORDER, bottomY, 7.0F, 159.0F, innerWidth, BOTTOM_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, rightEdgeX, bottomY, 169.0F, 159.0F, BORDER, BOTTOM_HEIGHT, 256, 256, tintColor);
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
		BlockContainerSpec spec = BLOCK_CONTAINERS.get(block);
		if (spec != null) {
			return spec;
		}
		if (block instanceof CopperChestBlock copper) {
			int tint = switch (copper.getState()) {
				case UNAFFECTED -> 0xFFA75C44;
				case EXPOSED -> 0xFF916F5E;
				case WEATHERED -> 0xFF618560;
				case OXIDIZED -> 0xFF498C75;
			};
			return new BlockContainerSpec(9, 3, 27, tint);
		}
		if (block instanceof ShelfBlock) {
			return new BlockContainerSpec(3, 1, 3, DEFAULT_SHELF_TINT);
		}
		return null;
	}

	private static int bundleTint(Item item) {
		return BUNDLE_TINTS.getOrDefault(item, DEFAULT_BUNDLE_TINT);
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
