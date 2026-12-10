package net.anzhi.simplebackpacks.menu;

import net.anzhi.simplebackpacks.item.BackpackType;
import net.anzhi.simplebackpacks.registry.ModMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/** Slots laid out in a rounded shape: 7, 8, 9, 8 and 7 per row, centered. */
public class ArmoredBackpackMenu extends BackpackMenu {
    private static final int[] ROW_SIZES = {7, 8, 9, 8, 7};

    public ArmoredBackpackMenu(int id, Inventory playerInventory, ItemStack backpack, Source source, IItemHandler inventory) {
        super(ModMenus.ARMORED_BACKPACK.get(), id, playerInventory, backpack, source, BackpackType.ARMORED, inventory);
    }

    @Override
    protected void addContainerSlots(IItemHandler inventory, Player player) {
        int index = 0;
        for (int row = 0; row < ROW_SIZES.length; row++) {
            int indent = (9 - ROW_SIZES[row]) * SLOT_SIZE / 2;
            for (int col = 0; col < ROW_SIZES[row]; col++) {
                addSlot(createSlot(inventory, index++,LEFT + indent + col * SLOT_SIZE, TOP + row * SLOT_SIZE));
            }
        }
    }
}
