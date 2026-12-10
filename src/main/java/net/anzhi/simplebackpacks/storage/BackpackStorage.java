package net.anzhi.simplebackpacks.storage;

import net.anzhi.simplebackpacks.item.BackpackItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Where every backpack's contents live, keyed by the UUID stored in the backpack's ItemStack.
 * Lives in the overworld's data storage: loaded while the server runs, never unloaded with chunks.
 * Saved to {@code data/simplebackpacks_backpacks.dat}.
 */
public class BackpackStorage extends SavedData {
    private static final String NAME = "simplebackpacks_backpacks";

    private final Map<UUID, ItemStackHandler> inventories = new HashMap<>();
    private final Map<UUID, ShulkerTarget> shulkerLinks = new HashMap<>();

    public static BackpackStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(BackpackStorage::load, BackpackStorage::new, NAME);
    }

    public ItemStackHandler inventory(UUID id, int size) {
        return inventories.computeIfAbsent(id, key -> createInventory(size));
    }

    public @Nullable ItemStackHandler existingInventory(UUID id) {
        return inventories.get(id);
    }

    public @Nullable ItemStackHandler removeInventory(UUID id) {
        return inventories.remove(id);
    }

    public @Nullable ShulkerTarget shulkerLink(UUID id) {
        return shulkerLinks.get(id);
    }

    public void link(UUID id, ShulkerTarget target) {
        shulkerLinks.put(id, target);
    }

    public void unlink(UUID id) {
        shulkerLinks.remove(id);
    }

    private static ItemStackHandler createInventory(int size) {
        return new ItemStackHandler(size) {
            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return !(stack.getItem() instanceof BackpackItem);
            }
        };
    }

    /*
     * Menus change stacks in place (stack.grow) without notifying the handler, so a dirty flag
     * would miss changes. The data is small: save it on every world save instead.
     */
    @Override
    public boolean isDirty() {
        return true;
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag tag) {
        ListTag inventoryList = new ListTag();
        inventories.forEach((id, handler) -> {
            CompoundTag entry = handler.serializeNBT();
            entry.putUUID("Id", id);
            inventoryList.add(entry);
        });
        tag.put("Inventories", inventoryList);

        ListTag linkList = new ListTag();
        shulkerLinks.forEach((id, target) -> {
            CompoundTag entry = target.save();
            entry.putUUID("Id", id);
            linkList.add(entry);
        });
        tag.put("ShulkerLinks", linkList);
        return tag;
    }

    private static BackpackStorage load(CompoundTag tag) {
        BackpackStorage storage = new BackpackStorage();
        for (Tag element : tag.getList("Inventories", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            ItemStackHandler handler = createInventory(0);
            handler.deserializeNBT(entry);
            storage.inventories.put(entry.getUUID("Id"), handler);
        }
        for (Tag element : tag.getList("ShulkerLinks", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            storage.shulkerLinks.put(entry.getUUID("Id"), ShulkerTarget.load(entry));
        }
        return storage;
    }
}
