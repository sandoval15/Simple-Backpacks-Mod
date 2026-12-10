package net.anzhi.simplebackpacks.item;

import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.anzhi.simplebackpacks.menu.EnderBackpackMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/** Also gives access to the player's ender chest. */
public class EnderBackpackItem extends BackpackItem {
    public EnderBackpackItem() {
        super(BackpackType.ENDER);
    }

    @Override
    protected BackpackMenu createMenu(int id, Inventory playerInventory, ItemStack stack, BackpackMenu.Source source, IItemHandler inventory) {
        return new EnderBackpackMenu(id, playerInventory, stack, source, inventory);
    }
}
