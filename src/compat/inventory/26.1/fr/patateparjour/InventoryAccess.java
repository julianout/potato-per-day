package fr.patateparjour;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

final class InventoryAccess {
    private InventoryAccess() {}

    static void give(Inventory inventory, ItemStack stack) {
        inventory.placeItemBackInInventory(stack);
    }
}
