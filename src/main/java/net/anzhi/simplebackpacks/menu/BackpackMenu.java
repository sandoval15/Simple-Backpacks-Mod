package net.anzhi.simplebackpacks.menu;

import net.anzhi.simplebackpacks.item.BackpackItem;
import net.anzhi.simplebackpacks.item.BackpackType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/**
 * Menu of a backpack whose slots form a plain 9-wide grid (basic and big backpacks).
 * Backpacks with another layout extend it and override {@link #addContainerSlots}.
 */
public class BackpackMenu extends AbstractContainerMenu {
    protected static final int SLOT_SIZE = 18;
    protected static final int LEFT = 8;
    protected static final int TOP = 18;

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

    @FunctionalInterface
    public interface Factory<M extends BackpackMenu> {
        M create(int id, Inventory playerInventory, ItemStack backpack, Source source, BackpackType type, IItemHandler inventory);
    }

    private final ItemStack backpack;
    private final Source source;
    private final BackpackType type;
    private final int containerSlots;

    public static void writeToNetwork(FriendlyByteBuf buf, BackpackType type, Source source) {
        buf.writeEnum(type);
        buf.writeEnum(source);
    }

    /**
     * Client side: the backpack is looked up from the source sent by the server. The client never
     * sees the real inventory: it gets an empty one of the same size that the menu sync fills.
     */
    public static <M extends BackpackMenu> MenuType<M> menuType(Factory<M> factory) {
        return IForgeMenuType.create((id, playerInventory, buf) -> {
            BackpackType type = buf.readEnum(BackpackType.class);
            Source source = buf.readEnum(Source.class);
            return factory.create(id, playerInventory, source.locate(playerInventory.player), source, type,
                    new ItemStackHandler(type.slots()));
        });
    }

    /**
     * Subclasses must not rely on their own fields inside {@link #addContainerSlots}:
     * it runs from this constructor, before they are initialized.
     */
    public BackpackMenu(MenuType<?> menuType, int id, Inventory playerInventory, ItemStack backpack, Source source,
                        BackpackType type, IItemHandler inventory) {
        super(menuType, id);
        this.backpack = backpack;
        this.source = source;
        this.type = type;

        addContainerSlots(inventory, playerInventory.player);
        this.containerSlots = slots.size();
        addPlayerInventory(playerInventory);

        playOpenSound(playerInventory.player);
    }

    public BackpackType getBackpackType() {
        return type;
    }

    /** Adds every slot that isn't the player's inventory. Shift-click moves items between these and the player's. */
    protected void addContainerSlots(IItemHandler inventory, Player player) {
        for (int i = 0; i < type.slots(); i++) {
            addSlot(createSlot(inventory, i, LEFT + (i % 9) * SLOT_SIZE, TOP + (i / 9) * SLOT_SIZE));
        }
    }

    /** A slot of the backpack's own inventory. Called from the constructor, like addContainerSlots. */
    protected Slot createSlot(IItemHandler inventory, int index, int x, int y) {
        return new BackpackSlot(inventory, index, x, y);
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
