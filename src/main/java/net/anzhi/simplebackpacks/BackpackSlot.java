package net.anzhi.simplebackpacks;

import net.anzhi.simplebackpacks.item.BackpackItem;

import net.minecraftforge.items.SlotItemHandler;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import net.minecraftforge.items.IItemHandler;

public class BackpackSlot extends SlotItemHandler{

    public BackpackSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition)
    {
        super(itemHandler, index, xPosition, yPosition);
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack)
    {
    	return super.mayPlace(stack) && !(stack.getItem() instanceof BackpackItem);
    }
}
