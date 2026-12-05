package net.anzhi.simplebackpacks.menu;

import net.anzhi.simplebackpacks.item.BackpackItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/** A backpack slot that refuses other backpacks. */
public class BackpackSlot extends SlotItemHandler {
    public BackpackSlot(IItemHandler handler, int index, int x, int y) {
        super(handler, index, x, y);
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return !(stack.getItem() instanceof BackpackItem) && super.mayPlace(stack);
    }
}
