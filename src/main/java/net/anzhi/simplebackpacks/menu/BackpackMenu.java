package net.anzhi.simplebackpacks.menu;

import net.anzhi.simplebackpacks.item.BackpackItem;
import net.anzhi.simplebackpacks.item.BackpackType;
import net.anzhi.simplebackpacks.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

public class BackpackMenu extends AbstractContainerMenu {
    private static final int SLOT_SIZE = 18;
    private static final int LEFT = 8;
    private static final int TOP = 18;

    /** Where the opened backpack is. */
    public enum Source {
        BACK, MAIN_HAND, OFF_HAND;

        public static Source fromHand(InteractionHand hand) {
            return hand == InteractionHand.MAIN_HAND ? MAIN_HAND : OFF_HAND;
        }

        ItemStack locate(Player player) {
            return switch (this) {
                case MAIN_HAND -> player.getMainHandItem();
                case OFF_HAND -> player.getOffhandItem();
                case BACK -> CuriosApi.getCuriosInventory(player).resolve()
                        .flatMap(curios -> curios.findFirstCurio(stack -> stack.getItem() instanceof BackpackItem))
                        .map(SlotResult::stack)
                        .orElse(ItemStack.EMPTY);
            };
        }
    }

    private final ItemStack backpack;
    private final Source source;
    private final BackpackType type;
    private final int containerSlots;

    public static void writeToNetwork(FriendlyByteBuf buf, BackpackType type, Source source) {
        buf.writeEnum(type);
        buf.writeEnum(source);
    }

    /** Client side: the backpack is looked up from the source sent by the server. */
    public static BackpackMenu fromNetwork(int id, Inventory playerInventory, FriendlyByteBuf buf) {
        BackpackType type = buf.readEnum(BackpackType.class);
        Source source = buf.readEnum(Source.class);
        return new BackpackMenu(id, playerInventory, source.locate(playerInventory.player), source, type);
    }

    public BackpackMenu(int id, Inventory playerInventory, ItemStack backpack, Source source, BackpackType type) {
        super(ModMenus.BACKPACK.get(), id);
        this.backpack = backpack;
        this.source = source;
        this.type = type;

        IItemHandler inventory = backpack.getCapability(ForgeCapabilities.ITEM_HANDLER)
                .orElseGet(() -> new ItemStackHandler(type.slots()));
        addBackpackSlots(inventory);
        if (type == BackpackType.ENDER) {
            addEnderChestSlots(playerInventory.player);
        }
        this.containerSlots = slots.size();
        addPlayerInventory(playerInventory);

        playOpenSound(playerInventory.player);
    }

    public BackpackType getBackpackType() {
        return type;
    }

    private void addBackpackSlots(IItemHandler inventory) {
        if (type == BackpackType.ARMORED) {
            // Rounded shape: 7, 8, 9, 8, 7 slots per row, centered.
            int[] rowSizes = {7, 8, 9, 8, 7};
            int index = 0;
            for (int row = 0; row < rowSizes.length; row++) {
                int indent = (9 - rowSizes[row]) * SLOT_SIZE / 2;
                for (int col = 0; col < rowSizes[row]; col++) {
                    addSlot(new BackpackSlot(inventory, index++, LEFT + indent + col * SLOT_SIZE, TOP + row * SLOT_SIZE));
                }
            }
            return;
        }
        for (int i = 0; i < type.slots(); i++) {
            addSlot(new BackpackSlot(inventory, i, LEFT + (i % 9) * SLOT_SIZE, TOP + (i / 9) * SLOT_SIZE));
        }
    }

    private void addEnderChestSlots(Player player) {
        int firstRow = type.slots() / 9;
        for (int i = 0; i < BackpackType.ENDER_CHEST_SLOTS; i++) {
            addSlot(new Slot(player.getEnderChestInventory(), i,
                    LEFT + (i % 9) * SLOT_SIZE, TOP + (firstRow + i / 9) * SLOT_SIZE));
        }
    }

    private void addPlayerInventory(Inventory playerInventory) {
        int y = type.playerInventoryY();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + (row + 1) * 9, LEFT + col * SLOT_SIZE, y + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, LEFT + col * SLOT_SIZE, y + 58));
        }
    }

    private void playOpenSound(Player player) {
        if (!player.level().isClientSide()) {
            player.level().playSound(null, player.blockPosition(), type.openSound(), SoundSource.NEUTRAL, type.soundVolume(), 1.0F);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !backpack.isEmpty() && source.locate(player) == backpack;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = index < containerSlots
                ? moveItemStackTo(stack, containerSlots, slots.size(), true)
                : moveItemStackTo(stack, 0, containerSlots, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        playOpenSound(player);
    }
}
