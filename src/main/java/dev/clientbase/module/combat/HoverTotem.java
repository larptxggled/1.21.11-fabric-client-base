package dev.clientbase.module.combat;

import dev.clientbase.mixin.AbstractContainerScreenAccessor;
import dev.clientbase.module.Category;
import dev.clientbase.module.Module;
import dev.clientbase.setting.BooleanSetting;
import dev.clientbase.setting.NumberSetting;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Point at a totem in your inventory: it moves to your offhand, the next one to your hotbar. */
public class HoverTotem extends Module {
	private final NumberSetting delay = add(new NumberSetting("Delay (ticks)", 2, 0, 20, 1));
	private final BooleanSetting hotbar = add(new BooleanSetting("Fill hotbar", true));
	private final NumberSetting hotbarSlot = add(new NumberSetting("Hotbar slot", 9, 1, 9, 1));

	private int ticksToWait;

	public HoverTotem() {
		super("Hover Totem", "Equips the totem under your mouse", Category.COMBAT);
		hotbarSlot.visibleWhen(hotbar::get);
	}

	@Override
	public void onTick() {
		// Only your own inventory: chests and other containers are left alone.
		if (!(mc.screen instanceof InventoryScreen screen)) {
			ticksToWait = 0;
			return;
		}
		if (ticksToWait > 0) {
			ticksToWait--;
			return;
		}

		Slot hovered = ((AbstractContainerScreenAccessor) screen).clientbase$getHoveredSlot();
		if (hovered == null || !isTotem(hovered.getItem())) return;
		// You are moving an item yourself right now.
		if (!screen.getMenu().getCarried().isEmpty()) return;

		int slot = hotbarSlot.getInt() - 1;
		if (!isTotem(mc.player.getOffhandItem())) {
			swap(hovered, Inventory.SLOT_OFFHAND);
		} else if (hotbar.get() && hovered.getContainerSlot() != Inventory.SLOT_OFFHAND
				&& !isTotem(mc.player.getInventory().getItem(slot))) {
			swap(hovered, slot);
		}
	}

	/** The same click the game makes when you press a number key or F over a slot. */
	private void swap(Slot from, int inventorySlot) {
		mc.gameMode.handleInventoryMouseClick(
				mc.player.containerMenu.containerId, from.index, inventorySlot, ClickType.SWAP, mc.player);
		ticksToWait = delay.getInt();
	}

	private static boolean isTotem(ItemStack stack) {
		return stack.is(Items.TOTEM_OF_UNDYING);
	}
}
