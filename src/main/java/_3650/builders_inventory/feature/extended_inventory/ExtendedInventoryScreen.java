package _3650.builders_inventory.feature.extended_inventory;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import _3650.builders_inventory.BuildersInventory;
import _3650.builders_inventory.ModKeybinds;
import _3650.builders_inventory.api.util.GuiUtil;
import _3650.builders_inventory.api.widgets.exbutton.ExtendedImageButton;
import _3650.builders_inventory.api.widgets.exbutton.ExtendedImageButtonGui;
import _3650.builders_inventory.api.widgets.exbutton.ExtendedImageDualButton;
import _3650.builders_inventory.config.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeInventoryListener;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class ExtendedInventoryScreen extends AbstractContainerScreen<ExtendedInventoryMenu> {
	
	public static final Identifier BACKGROUND = BuildersInventory.modId("textures/gui/container/extended_inventory/inventory.png");
	public static final Identifier BACKGROUND_LOCKED = BuildersInventory.modId("textures/gui/container/extended_inventory/inventory_locked.png");
	public static final Identifier BACKGROUND_INVALID = BuildersInventory.modId("textures/gui/container/extended_inventory/inventory_invalid.png");
	
	private static final WidgetSprites SPRITES_BUTTON_REPAIR = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_repair"),
			BuildersInventory.modId("extended_inventory/button_repair_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_ORGANIZE = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_organize"),
			BuildersInventory.modId("extended_inventory/button_organize_disabled"),
			BuildersInventory.modId("extended_inventory/button_organize_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_DELETE = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_delete"),
			BuildersInventory.modId("extended_inventory/button_delete_disabled"),
			BuildersInventory.modId("extended_inventory/button_delete_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_ICON = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_icon"),
			BuildersInventory.modId("extended_inventory/button_icon_disabled"),
			BuildersInventory.modId("extended_inventory/button_icon_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_RENAME = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_rename"),
			BuildersInventory.modId("extended_inventory/button_rename_disabled"),
			BuildersInventory.modId("extended_inventory/button_rename_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_UNLOCKED = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_lock_unlocked"),
			BuildersInventory.modId("extended_inventory/button_lock_unlocked_disabled"),
			BuildersInventory.modId("extended_inventory/button_lock_unlocked_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_LOCKED = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_lock_locked"),
			BuildersInventory.modId("extended_inventory/button_lock_locked_disabled"),
			BuildersInventory.modId("extended_inventory/button_lock_locked_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_LEFT = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_switch_left"),
			BuildersInventory.modId("extended_inventory/button_switch_left_disabled"),
			BuildersInventory.modId("extended_inventory/button_switch_left_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_RIGHT = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_switch_right"),
			BuildersInventory.modId("extended_inventory/button_switch_right_disabled"),
			BuildersInventory.modId("extended_inventory/button_switch_right_highlighted"));
	private static final WidgetSprites SPRITES_BUTTON_RIGHT_NEW = new WidgetSprites(
			BuildersInventory.modId("extended_inventory/button_switch_right_new"),
			BuildersInventory.modId("extended_inventory/button_switch_right_new_highlighted"));
	
	private final ExtendedImageButtonGui exGui = new ExtendedImageButtonGui();
	
	private CreativeInventoryListener listener;
	
	// Top Buttons
	private ExtendedImageButton buttonRepair;
	// Toolbar Buttons
	private ExtendedImageButton buttonOrganize;
	private ExtendedImageButton buttonDelete;
	private ExtendedImageButton buttonIcon;
	private ExtendedImageButton buttonRename;
	private ExtendedImageDualButton buttonLock;
	// Switch Buttons
	private ExtendedImageButton buttonLeft;
	private ExtendedImageDualButton buttonRight;
	
	private Component pageTitle;
	
	public ExtendedInventoryScreen(Player player) {
		super(new ExtendedInventoryMenu(0, player.inventoryMenu), player.getInventory(), Component.translatable("container.builders_inventory.extended_inventory"), 212, 222);
		player.containerMenu = this.menu;
		this.titleLabelX += 18;
		this.inventoryLabelX += 18;
		this.inventoryLabelY = this.imageHeight - 94;
		this.pageTitle = this.title;
		this.createAllButtons();
	}
	
	@Override
	protected void init() {
		if (this.minecraft.player != null && this.minecraft.player.hasInfiniteMaterials()) {
			super.init();
			
			//ExGUI
			this.exGui.init();
			
			// Listener
			this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
			this.listener = new CreativeInventoryListener(this.minecraft);
			this.minecraft.player.inventoryMenu.addSlotListener(this.listener);
			
			// Create Buttons
			this.createAllButtons();
			// Top 
			this.addRenderableWidget(this.buttonRepair);
			// Toolbar Buttons
			this.addRenderableWidget(this.buttonOrganize);
			this.addRenderableWidget(this.buttonDelete);
			this.addRenderableWidget(this.buttonIcon);
			this.addRenderableWidget(this.buttonRename);
			this.addRenderableWidget(this.buttonLock);
			// Switch Buttons
			this.addRenderableWidget(this.buttonLeft);
			this.addRenderableWidget(this.buttonRight);
			
			// Page Title
			this.updatePageTitle();
		} else {
			ExtendedInventory.close(this.minecraft);
		}
	}
	
	@Override
	public void removed() {
		super.removed();
		if (this.minecraft.player != null && this.minecraft.player.getInventory() != null) {
			this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
		}
	}
	
	private void createAllButtons() {
		// Top Buttons
		this.buttonRepair = new ExtendedImageButton(this.leftPos + 192, this.topPos + 4, 12, 12,
				SPRITES_BUTTON_REPAIR,
				(button, input) -> {
					int page = ExtendedInventory.getPage();
					ExtendedInventoryPages.reset(page);
					ExtendedInventory.setPage(page);
					ExtendedInventory.refreshScreen(this);
				},
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.repair").withStyle(ChatFormatting.WHITE),
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.repair.warn").withStyle(ChatFormatting.RED));
		
		// Toolbar Buttons
		this.buttonOrganize = new ExtendedImageButton(this.leftPos + 172, this.topPos + 126, 12, 12,
				SPRITES_BUTTON_ORGANIZE,
				(button, input) -> ExtendedInventory.openOrganizeScreen(this.minecraft),
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.organize").withStyle(ChatFormatting.WHITE));
		this.buttonDelete = new ExtendedImageButton(this.leftPos + 154, this.topPos + 126, 12, 12,
				SPRITES_BUTTON_DELETE,
				(button, input) -> ExtendedInventory.openDeleteScreen(this.minecraft),
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.delete").withStyle(ChatFormatting.WHITE),
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.delete.desc").withStyle(ChatFormatting.GRAY));
		this.buttonIcon = new ExtendedImageButton(this.leftPos + 136, this.topPos + 126, 12, 12,
				SPRITES_BUTTON_ICON,
				(button, input) -> ExtendedInventory.openIconSelectScreen(this.minecraft),
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.icon").withStyle(ChatFormatting.WHITE),
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.icon.desc").withStyle(ChatFormatting.GRAY));
		this.buttonRename = new ExtendedImageButton(this.leftPos + 118, this.topPos + 126, 12, 12,
				SPRITES_BUTTON_RENAME,
				(button, input) -> ExtendedInventory.openRenameScreen(this.minecraft),
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.rename").withStyle(ChatFormatting.WHITE));
		this.buttonLock = new ExtendedImageDualButton(this.leftPos + 100, this.topPos + 126, 12, 12,
				SoundEvents.LODESTONE_COMPASS_LOCK,
				SPRITES_BUTTON_UNLOCKED,
				(button, input) -> ExtendedInventory.lock(this),
				List.of(
						Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.lock").withStyle(ChatFormatting.WHITE),
						Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.lock.desc.1").withStyle(ChatFormatting.GRAY),
						Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.lock.desc.2").withStyle(ChatFormatting.GRAY)),
				SoundEvents.IRON_TRAPDOOR_OPEN,
				SPRITES_BUTTON_LOCKED,
				(button, input) -> ExtendedInventory.unlock(this),
				List.of(
						Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.unlock").withStyle(ChatFormatting.WHITE),
						Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.unlock.desc").withStyle(ChatFormatting.GRAY))
				);
		
		// Switch Buttons
		this.buttonLeft = new ExtendedImageButton(this.leftPos + 6, this.topPos + 17, 16, 108,
				SPRITES_BUTTON_LEFT,
				(button, input) -> {
					ExtendedInventory.switchLeft(this);
					this.updatePageTitle();
				},
				Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.left").withStyle(ChatFormatting.WHITE));
		this.buttonRight = new ExtendedImageDualButton(this.leftPos + 190, this.topPos + 17, 16, 108,
				SPRITES_BUTTON_RIGHT,
				(button, input) -> {
					ExtendedInventory.switchRight(this);
					this.updatePageTitle();
				},
				List.of(
						Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.right").withStyle(ChatFormatting.WHITE)),
				SPRITES_BUTTON_RIGHT_NEW,
				(button, input) -> {
					ExtendedInventory.createPageAndSwitch(this);
					this.updatePageTitle();
					this.clearFocus();
				},
				List.of(
						Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.right").withStyle(ChatFormatting.WHITE),
						Component.translatable("container.builders_inventory.extended_inventory.tooltip.button.right_new").withStyle(ChatFormatting.GREEN))
				);
		
		updateButtons();
	}
	
	public void updateButtons() {
		// Reused Data
		boolean validPage = ExtendedInventory.PAGE_CONTAINER.isValid();
		boolean lockedPage = ExtendedInventory.PAGE_CONTAINER.isLocked();
		
		if (ExtendedInventoryPages.isValid()) {
			// Top Buttons
			this.buttonRepair.setVisible(!validPage);
			// Toolbar Buttons
			this.buttonDelete.active = true;
			this.buttonIcon.active = validPage;
			this.buttonRename.active = validPage;
			this.buttonLock.secondMode = lockedPage;
			// Switch Buttons
			int page = ExtendedInventory.getPage();
			this.buttonLeft.active = page > 0;
			this.buttonRight.secondMode = page >= ExtendedInventoryPages.size() - 1;
			if (this.buttonRight.secondMode) this.clearFocus();
		} else {
			// Top Buttons
			this.buttonRepair.setVisible(false);
			// Toolbar Buttons
			this.buttonDelete.active = false;
			this.buttonIcon.active = false;
			this.buttonRename.active = false;
			this.buttonLock.active = false;
			this.buttonLock.secondMode = lockedPage;
			// Switch Buttons
			this.buttonLeft.active = false;
			this.buttonRight.active = false;
			this.buttonRight.secondMode = false;
		}
	}
	
	public void updatePageTitle() {
		this.pageTitle = ExtendedInventory.pageTitle(ExtendedInventory.getPage());
	}
	
	@Override
	protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget) {
		this.exGui.addRenderableWidget(widget);
		return super.addRenderableWidget(widget);
	}
	
	@Override
	protected void clearWidgets() {
		this.exGui.clearWidgets();
		super.clearWidgets();
	}
	
	@Override
	public void extractRenderState(GuiGraphicsExtractor gui) {
		super.extractRenderState(gui);
		this.exGui.renderTooltip(font, gui);
	}
	
	@Override
	protected void extractLabels(GuiGraphicsExtractor gui) {
		gui.text(this.font, this.pageTitle, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
		gui.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF404040, false);
	}
	
	@Override
	public void extractBackground(GuiGraphicsExtractor gui) {
		super.extractBackground(gui);
		int relX = (this.width - this.imageWidth) / 2;
		int relY = (this.height - this.imageHeight) / 2;
		Identifier bg = ExtendedInventory.PAGE_CONTAINER.isValid() ? ExtendedInventory.PAGE_CONTAINER.isLocked() ? BACKGROUND_LOCKED : BACKGROUND : BACKGROUND_INVALID;
		GuiUtil.blitScreenBackground(gui, bg, relX, relY, this.imageWidth, this.imageHeight);
	}
	
	@Override
	protected void slotClicked(SlotWidget slotWidget, int slotId, int mouseButton, ContainerInput type) {
		final Slot slot = slotWidget != null ? slotWidget.slot() : null;
		type = slotId == -999 && type == ContainerInput.PICKUP ? ContainerInput.THROW : type;
		if (slot == this.menu.destroyItemSlot) {
			var clear = Config.instance().extended_inventory_clear_behavior;
			if (type == ContainerInput.QUICK_MOVE && clear != ExtendedInventoryClearBehavior.NONE) {
				if (clear.player) {
					for (int i = 0; i < this.minecraft.player.inventoryMenu.getItems().size(); i++) {
						this.minecraft.player.inventoryMenu.getSlot(i).set(ItemStack.EMPTY);
						this.minecraft.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, i);
					}
					this.minecraft.player.inventoryMenu.broadcastChanges();
				}
				if (clear.extended) {
					ExtendedInventory.PAGE_CONTAINER.clearContent();
				}
			} else {
				this.menu.setCarried(ItemStack.EMPTY);
			}
		} else if (slot != null && !slot.mayPickup(this.minecraft.player)) {
			return;
		} else if (ExtendedInventory.PAGE_CONTAINER.isLocked() && slot instanceof ExtendedInventoryMenu.ExtendedInventorySlot && type != ContainerInput.SWAP) {
			// Slot is guaranteed not null by the instanceof i think
			ItemStack carried = this.menu.getCarried();
			ItemStack stack = slot.getItem();
			
			if (type == ContainerInput.QUICK_CRAFT) return; // not my problem
			
			if (type == ContainerInput.SWAP) {
				if (!stack.isEmpty()) {
					this.minecraft.player.getInventory().setItem(mouseButton, stack.copyWithCount(stack.getMaxStackSize()));
					this.minecraft.player.inventoryMenu.broadcastChanges();
				}
				return;
			}
			
			if (type == ContainerInput.CLONE) {
				if (carried.isEmpty() && !stack.isEmpty()) {
					this.menu.setCarried(stack.copyWithCount(stack.getMaxStackSize()));
				}
				return;
			}
			
			if (type == ContainerInput.THROW) {
				if (!stack.isEmpty()) {
					ItemStack drop = stack.copyWithCount(mouseButton == 0 ? 1 : stack.getMaxStackSize());
					this.minecraft.player.drop(drop, true, Prediction.PREDICTED);
					this.minecraft.gameMode.handleCreativeModeItemDrop(drop);
				}
				return;
			}
			
			if (!carried.isEmpty() && !stack.isEmpty() && ItemStack.isSameItemSameComponents(carried, stack)) {
				if (mouseButton == 0) {
					if (type == ContainerInput.QUICK_MOVE) {
						carried.setCount(carried.getMaxStackSize());
					} else if (carried.getCount() < carried.getMaxStackSize()) {
						carried.grow(1);
					}
				} else {
					if (type == ContainerInput.QUICK_MOVE) {
						this.menu.setCarried(ItemStack.EMPTY);
					} else {
						carried.shrink(1);
					}
				}
			} else if (carried.isEmpty() && !stack.isEmpty()) {
				this.menu.setCarried(stack.copyWithCount(type == ContainerInput.QUICK_MOVE ? stack.getMaxStackSize() : stack.getCount()));
			} else if (mouseButton == 0) {
				this.menu.setCarried(ItemStack.EMPTY);
			} else if (!carried.isEmpty()) {
				carried.shrink(1);
			}
		} else if (type == ContainerInput.QUICK_CRAFT && slot == null) {
			this.minecraft.player.inventoryMenu.clicked(slotId, mouseButton, type, this.minecraft.player);
			this.menu.clicked(slotId, mouseButton, type, this.minecraft.player);
			this.minecraft.player.inventoryMenu.broadcastChanges();
		} else if (slot instanceof ExtendedInventoryMenu.WrappedSlot wrappedSlot) {
			this.wrappedSlotClicked(wrappedSlot.target, slotId, mouseButton, type);
		} else if (type == ContainerInput.THROW && slot != null && slot.hasItem()) {
			ItemStack stack = slot.remove(mouseButton == 0 ? 1 : slot.getItem().getMaxStackSize());
			this.minecraft.player.drop(stack, true, Prediction.PREDICTED);
			this.minecraft.gameMode.handleCreativeModeItemDrop(stack);
		} else if (type == ContainerInput.THROW && !this.menu.getCarried().isEmpty()) {
			this.minecraft.player.drop(this.menu.getCarried(), true, Prediction.PREDICTED);
			this.minecraft.gameMode.handleCreativeModeItemDrop(this.menu.getCarried());
			this.menu.setCarried(ItemStack.EMPTY);
		} else if (type == ContainerInput.SWAP) {
			ExtendedInventory.swapItem(this.minecraft, slotId + 36, mouseButton);
		} else {
			this.menu.clicked(slotId, mouseButton, type, this.minecraft.player);
		}
	}
	
	private void wrappedSlotClicked(Slot target, int slotId, int mouseButton, ContainerInput type) {
		if (type == ContainerInput.THROW && target != null && target.hasItem()) {
			ItemStack stack = target.remove(mouseButton == 0 ? 1 : target.getItem().getMaxStackSize());
			ItemStack remaining = target.getItem();
			this.minecraft.player.drop(stack, true, Prediction.PREDICTED);
			this.minecraft.gameMode.handleCreativeModeItemDrop(stack);
			this.minecraft.gameMode.handleCreativeModeItemAdd(remaining, target.index);
		} else if (type == ContainerInput.PICKUP_ALL || type == ContainerInput.QUICK_MOVE) {
			this.menu.clicked(slotId, mouseButton, type, this.minecraft.player);
			this.minecraft.player.inventoryMenu.broadcastChanges();
		} else {
			this.minecraft.player.inventoryMenu.clicked(target.index, mouseButton, type, this.minecraft.player);
			this.minecraft.player.inventoryMenu.broadcastChanges();
		}
	}
	
	@Override
	public boolean keyPressed(KeyEvent event) {
		if (ModKeybinds.OPEN_EXTENDED_INVENTORY.matches(event)) {
			ExtendedInventory.close(this.minecraft);
			return true;
		} else return super.keyPressed(event);
	}
	
	@Override
	protected void containerTick() {
		super.containerTick();
		if (this.minecraft.player != null && !this.minecraft.player.hasInfiniteMaterials()) {
			ExtendedInventory.close(this.minecraft);
		}
	}
	
	private final SlotWidget.TooltipProvider tooltipProvider = (slot, stack) -> {
		if (!ExtendedInventoryPages.isValid()) {
			return Tooltip.createForItem(List.of(
					Component.translatable("container.builders_inventory.extended_inventory.tooltip.failed_load.title").withStyle(ChatFormatting.RED),
					Component.translatable("container.builders_inventory.extended_inventory.tooltip.failed_load.desc.1").withStyle(ChatFormatting.WHITE),
					Component.translatable("container.builders_inventory.extended_inventory.tooltip.failed_load.desc.2").withStyle(ChatFormatting.WHITE)
					), ItemStack.EMPTY);
		}
		if (slot instanceof ExtendedInventoryMenu.ExtendedInventorySlot exSlot && !exSlot.exContainer.isValid()) {
			return Tooltip.createForItem(List.of(
					Component.translatable("container.builders_inventory.extended_inventory.tooltip.invalid_page.title").withStyle(ChatFormatting.RED),
					Component.translatable("container.builders_inventory.extended_inventory.tooltip.invalid_page.desc.1").withStyle(ChatFormatting.WHITE),
					Component.translatable("container.builders_inventory.extended_inventory.tooltip.invalid_page.desc.2").withStyle(ChatFormatting.WHITE),
					Component.translatable("container.builders_inventory.extended_inventory.tooltip.invalid_page.desc.3").withStyle(ChatFormatting.WHITE),
					Component.translatable("container.builders_inventory.extended_inventory.tooltip.invalid_page.desc.4").withStyle(ChatFormatting.WHITE)
					), ItemStack.EMPTY);
		}
		TooltipFlag.Default originalTooltipStyle = this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
		TooltipFlag tooltipStyle = slot instanceof ExtendedInventoryMenu.ExtendedInventorySlot exSlot && exSlot.exContainer.isLocked() ? originalTooltipStyle.asCreative() : originalTooltipStyle;
		List<Component> tooltipLines = stack.getTooltipLines(Item.TooltipContext.of(this.minecraft.level), this.minecraft.player, tooltipStyle);
		return Tooltip.createForItem(tooltipLines, stack);
	};
	
	@Override
	protected void updateSlotWidgets() {
		List<SlotWidget> widgets = new ArrayList<>();
		
		for (Slot slot : this.menu.slots) {
			if (slot == this.menu.destroyItemSlot) {
				widgets.add(new DestroyItemSlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos));
			} else if (slot instanceof ExtendedInventoryMenu.ExtendedInventorySlot exSlot) {
				widgets.add(new ExtendedInventorySlotWidget(exSlot));
			} else {
				widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, this.tooltipProvider));
			}
		}
		
		this.setSlotWidgets(widgets);
	}
	
	private class ExtendedInventorySlotWidget extends SlotWidget {
		
		private static final GroupNarration GRID_NARRATION = GroupNarration.grid(9, "narration.group_navigation.usage.slot");
		
		private final ExtendedInventoryMenu.ExtendedInventorySlot exSlot;
		
		public ExtendedInventorySlotWidget(ExtendedInventoryMenu.ExtendedInventorySlot exSlot) {
			super(
					exSlot,
					ExtendedInventoryScreen.this.minecraft,
					ExtendedInventoryScreen.this.imageWidth,
					ExtendedInventoryScreen.this.leftPos,
					ExtendedInventoryScreen.this.topPos,
					ExtendedInventoryScreen.this.tooltipProvider);
			this.exSlot = exSlot;
		}
		
		@Override
		protected Component createNarrationTitle(@Nullable Component groupName, @Nullable Component location) {
			if (!ExtendedInventory.PAGE_CONTAINER.isValid()) {
				return Component.translatable("narration.builders_inventory.extended_inventory.failed_load");
			}
			if (!this.exSlot.exContainer.isValid()) {
				return Component.translatable("narration.builders_inventory.extended_inventory.invalid_page");
			}
			Component contents = this.createNarrationContents();
			Component pageName = ExtendedInventoryScreen.this.pageTitle;
			int index = this.slot().getContainerSlot();
			int count = 6 * 9;
			Component position = GRID_NARRATION.position(index, count);
			return position == null
					? Component.translatable("narration.creative_item", contents, pageName)
					: Component.translatable("narration.creative_item.located", contents, pageName, position);
		}
		
		@Override
		protected @Nullable Component createNarrationUsage() {
			if (!ExtendedInventory.PAGE_CONTAINER.isValid() || !this.exSlot.exContainer.isValid()) return null;
			if (ExtendedInventory.PAGE_CONTAINER.isLocked()) {
				ItemStack carried = ExtendedInventoryScreen.this.menu.getCarried();
				if (carried.isEmpty()) return super.createNarrationUsage();
				else {
					ItemStack target = this.slot().getItem();
					String usageKey = "narration.slot.usage." + (this.isFocused() ? "focused." : "hovered.");
					if (ItemStack.isSameItemSameComponents(carried, target)) {
						return carried.getCount() + target.getCount() <= carried.getMaxStackSize() ? Component.translatable(usageKey + "pick_up") : null;
					} else {
						return Component.translatable(usageKey + "destroy", getItemNarration(carried));
					}
				}
			}
			return super.createNarrationUsage();
		}
		
	}
	
	private static class DestroyItemSlotWidget extends SlotWidget {
		
		private static final Component DESTROY_ITEM_SLOT_NAME = Component.translatable("inventory.binSlot");
		private static final Tooltip TOOLTIP = Tooltip.create(DESTROY_ITEM_SLOT_NAME);
		
		public DestroyItemSlotWidget(Slot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos) {
			super(slot, minecraft, containerWidth, leftPos, topPos, SlotWidget.defaultTooltipWithCustomEmpty(minecraft, TOOLTIP));
		}
		
		@Override
		protected Component createNarrationTitle(@Nullable Component groupName, @Nullable Component location) {
			return DESTROY_ITEM_SLOT_NAME;
		}
		
		@Override
		protected @Nullable Component createNarrationUsage() {
			ItemStack carried = this.minecraft.player.containerMenu.getCarried();
			return carried.isEmpty()
					? null
					: Component.translatable("narration.slot.usage." + (this.isFocused() ? "focused." : "hovered.") + "destroy", getItemNarration(carried));
		}
		
		@Override
		protected void updateTooltipNarration(NarrationElementOutput output) {
		}
		
	}
	
}
