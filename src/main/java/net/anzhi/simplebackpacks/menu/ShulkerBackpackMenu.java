package net.anzhi.simplebackpacks.menu;

import net.anzhi.simplebackpacks.item.BackpackType;
import net.anzhi.simplebackpacks.registry.ModMenus;
import net.anzhi.simplebackpacks.shulker.ShulkerChunkLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Opens the inventory of the linked shulker box, wherever it is. The shulker is the same object the
 * world uses: hoppers, other players and this menu all see the same contents.
 */
public class ShulkerBackpackMenu extends BackpackMenu {
    /** Null on the client, which only gets an empty inventory filled by the menu sync. */
    private final @Nullable ShulkerBoxBlockEntity shulker;

    public ShulkerBackpackMenu(int id, Inventory playerInventory, ItemStack backpack, Source source,
                               IItemHandler inventory, @Nullable ShulkerBoxBlockEntity shulker) {
        super(ModMenus.SHULKER_BACKPACK.get(), id, playerInventory, backpack, source, BackpackType.SHULKER, inventory);
        this.shulker = shulker;
        if (shulker != null) {
            shulker.startOpen(playerInventory.player);
        }
    }

    @Override
    protected Slot createSlot(IItemHandler inventory, int index, int x, int y) {
        return new BackpackSlot(inventory, index, x, y) {
            // Same rule as the shulker's own slots: no shulker boxes inside.
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem().canFitInsideContainerItems() && super.mayPlace(stack);
            }
        };
    }

    /** Called every server tick while the menu is open: keeps the shulker's chunk loaded. */
    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (shulker != null && shulker.getLevel() instanceof ServerLevel level) {
            ShulkerChunkLoader.keepLoaded(level, new ChunkPos(shulker.getBlockPos()));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        if (!super.stillValid(player)) {
            return false;
        }
        return shulker == null || (!shulker.isRemoved() && shulker.getLevel() != null
                && shulker.getLevel().getBlockEntity(shulker.getBlockPos()) == shulker);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (shulker != null && !shulker.isRemoved()) {
            shulker.stopOpen(player);
        }
    }
}
