package net.anzhi.simplebackpacks.menu;

import net.anzhi.simplebackpacks.item.BackpackType;
import net.anzhi.simplebackpacks.registry.ModMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/** The backpack's own grid followed by the player's ender chest. */
public class EnderBackpackMenu extends BackpackMenu {
    private static final int ENDER_CHEST_SLOTS = 27;

    public EnderBackpackMenu(int id, Inventory playerInventory, ItemStack backpack, Source source, IItemHandler inventory) {
        super(ModMenus.ENDER_BACKPACK.get(), id, playerInventory, backpack, source, BackpackType.ENDER, inventory);
    }

    @Override
    protected void addContainerSlots(IItemHandler inventory, Player player) {
        super.addContainerSlots(inventory, player);
        int firstRow = getBackpackType().slots() / 9;
        for (int i = 0; i < ENDER_CHEST_SLOTS; i++) {
            addSlot(new Slot(player.getEnderChestInventory(), i,
                    LEFT + (i % 9) * SLOT_SIZE, TOP + (firstRow + i / 9) * SLOT_SIZE));
        }
    }
}
