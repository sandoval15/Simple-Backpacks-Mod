package net.anzhi.simplebackpacks.item;

import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.anzhi.simplebackpacks.registry.ModEnchantments;
import net.anzhi.simplebackpacks.registry.ModMenus;
import net.anzhi.simplebackpacks.storage.BackpackStorage;
import net.anzhi.simplebackpacks.storage.BackpackTracker;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.UUID;
import java.util.stream.IntStream;

/**
 * The ItemStack only stores an id; the contents live in {@link BackpackStorage}, so copying the
 * stack never copies the inventory. A stack without id is a fresh, empty backpack.
 */
public class BackpackItem extends Item implements ICurioItem, GeoItem {
    public static final String BACK_SLOT = "back";
    private static final String ID_TAG = "BackpackId";
    /** Kept up to date by the server: the client can't see the storage but needs it for canUnequip. */
    private static final String FILLED_TAG = "Filled";

    private final BackpackType type;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public BackpackItem(BackpackType type) {
        super(new Item.Properties().stacksTo(1));
        this.type = type;
    }

    public BackpackType getType() {
        return type;
    }

    /** With Pocket Inventory the backpack can be opened from the hand and carried while full. */
    public static boolean hasPocketInventory(ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.POCKET_INVENTORY.get(), stack) > 0;
    }

    public static @Nullable UUID getId(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().hasUUID(ID_TAG) ? stack.getTag().getUUID(ID_TAG) : null;
    }

    protected static UUID getOrCreateId(ItemStack stack) {
        UUID id = getId(stack);
        if (id == null) {
            id = UUID.randomUUID();
            stack.getOrCreateTag().putUUID(ID_TAG, id);
        }
        return id;
    }

    /** Turns a clone into a fresh backpack: no inventory, no shulker link. */
    private static void forgetId(ItemStack stack) {
        stack.removeTagKey(ID_TAG);
        stack.removeTagKey(FILLED_TAG);
    }

    /** Server side: whether the backpack holds items (and so can't be carried in the inventory). */
    protected boolean hasContents(MinecraftServer server, ItemStack stack) {
        UUID id = getId(stack);
        ItemStackHandler inventory = id == null ? null : BackpackStorage.get(server).existingInventory(id);
        return inventory != null && IntStream.range(0, inventory.getSlots()).anyMatch(i -> !inventory.getStackInSlot(i).isEmpty());
    }

    private static void syncFilledFlag(ItemStack stack, boolean filled) {
        boolean flagged = stack.getTag() != null && stack.getTag().getBoolean(FILLED_TAG);
        if (filled && !flagged) {
            stack.getOrCreateTag().putBoolean(FILLED_TAG, true);
        } else if (!filled && flagged) {
            stack.removeTagKey(FILLED_TAG);
        }
    }

    public void openMenu(ServerPlayer player, ItemStack stack, BackpackMenu.Source source) {
        IItemHandler inventory = BackpackStorage.get(player.server).inventory(getOrCreateId(stack), type.slots());
        openScreen(player, stack, source, (id, playerInventory, p) -> createMenu(id, playerInventory, stack, source, inventory));
    }

    protected final void openScreen(ServerPlayer player, ItemStack stack, BackpackMenu.Source source, MenuConstructor menu) {
        NetworkHooks.openScreen(player, new SimpleMenuProvider(menu, stack.getHoverName()),
                buf -> BackpackMenu.writeToNetwork(buf, type, source));
    }

    /** Server side. Backpacks with their own menu override it; the client builds it from that menu's MenuType. */
    protected BackpackMenu createMenu(int id, Inventory playerInventory, ItemStack stack, BackpackMenu.Source source, IItemHandler inventory) {
        return new BackpackMenu(ModMenus.BACKPACK.get(), id, playerInventory, stack, source, type, inventory);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!hasPocketInventory(stack)) {
            return InteractionResultHolder.pass(stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            openMenu(serverPlayer, stack, BackpackMenu.Source.fromHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /**
     * Server side, every tick, for backpacks in an inventory or a Curios slot:
     * 1. a clone of another live backpack becomes a fresh one;
     * 2. a non-empty backpack without Pocket Inventory can't be carried in the inventory:
     *    it is equipped on the back if that slot is free, otherwise its contents are dropped.
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        MinecraftServer server = level.getServer();
        if (level.isClientSide() || server == null || !(entity instanceof LivingEntity living)) {
            return;
        }
        UUID id = getId(stack);
        if (id != null && !BackpackTracker.claim(id, stack, server.getTickCount())) {
            forgetId(stack);
            return;
        }
        boolean filled = hasContents(server, stack);
        syncFilledFlag(stack, filled);
        if (!filled || hasPocketInventory(stack) || isWorn(living, stack)) {
            return;
        }
        if (tryEquip(living, stack)) {
            return;
        }
        emptyForInventory(server, living, stack, id);
        syncFilledFlag(stack, false);
    }

    /** Server side: a full backpack is in the inventory and the back slot is taken. Drops its contents. */
    protected void emptyForInventory(MinecraftServer server, LivingEntity entity, ItemStack stack, UUID id) {
        IItemHandler inventory = BackpackStorage.get(server).inventory(id, type.slots());
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack content = inventory.extractItem(i, Integer.MAX_VALUE, false);
            if (!content.isEmpty()) {
                ItemEntity drop = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), content);
                drop.setPickUpDelay(10);
                entity.level().addFreshEntity(drop);
            }
        }
    }

    /** Burnt, blown up, despawned...: the contents drop where the backpack was, and its storage is freed. */
    @Override
    public void onDestroyed(ItemEntity itemEntity) {
        MinecraftServer server = itemEntity.level().getServer();
        UUID id = getId(itemEntity.getItem());
        if (server == null || id == null) {
            return;
        }
        BackpackStorage storage = BackpackStorage.get(server);
        storage.unlink(id);
        ItemStackHandler inventory = storage.removeInventory(id);
        if (inventory != null) {
            ItemUtils.onContainerDestroyed(itemEntity, IntStream.range(0, inventory.getSlots())
                    .mapToObj(inventory::getStackInSlot)
                    .filter(content -> !content.isEmpty()));
        }
    }

    /** Curios also calls inventoryTick on equipped stacks (slot -1), so the worn backpack must be skipped. */
    private static boolean isWorn(LivingEntity entity, ItemStack stack) {
        return CuriosApi.getCuriosInventory(entity).resolve()
                .flatMap(curios -> curios.findFirstCurio(worn -> worn == stack))
                .isPresent();
    }

    private static boolean tryEquip(LivingEntity entity, ItemStack stack) {
        return CuriosApi.getCuriosInventory(entity).resolve()
                .flatMap(curios -> curios.getStacksHandler(BACK_SLOT))
                .map(handler -> {
                    IItemHandler stacks = handler.getStacks();
                    if (!stacks.getStackInSlot(0).isEmpty()) {
                        return false;
                    }
                    stacks.insertItem(0, stack.split(1), false);
                    return true;
                })
                .orElse(false);
    }

    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
        if (hasPocketInventory(stack)) {
            return true;
        }
        MinecraftServer server = slotContext.entity().level().getServer();
        if (slotContext.entity().level().isClientSide() || server == null) {
            return stack.getTag() == null || !stack.getTag().getBoolean(FILLED_TAG);
        }
        return !hasContents(server, stack);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }
}
