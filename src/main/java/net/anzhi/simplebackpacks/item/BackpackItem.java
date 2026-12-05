package net.anzhi.simplebackpacks.item;

import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.anzhi.simplebackpacks.registry.ModEnchantments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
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

public class BackpackItem extends Item implements ICurioItem, GeoItem {
    public static final String BACK_SLOT = "back";
    private static final String INVENTORY_TAG = "Inventory";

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

    public static boolean isEmpty(ItemStack stack) {
        IItemHandler inventory = stack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (inventory == null) {
            return true;
        }
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public void openMenu(ServerPlayer player, ItemStack stack, BackpackMenu.Source source) {
        NetworkHooks.openScreen(player,
                new SimpleMenuProvider((id, inventory, p) -> new BackpackMenu(id, inventory, stack, source, type), stack.getHoverName()),
                buf -> BackpackMenu.writeToNetwork(buf, type, source));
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
     * A non-empty backpack without Pocket Inventory can't be carried in the inventory:
     * it is equipped on the back if that slot is free, otherwise its contents are dropped.
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level.isClientSide() || !(entity instanceof LivingEntity living)
                || hasPocketInventory(stack) || isEmpty(stack)) {
            return;
        }
        if (tryEquip(living, stack)) {
            return;
        }
        stack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(inventory -> {
            for (int i = 0; i < inventory.getSlots(); i++) {
                ItemStack content = inventory.extractItem(i, Integer.MAX_VALUE, false);
                if (!content.isEmpty()) {
                    ItemEntity drop = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), content);
                    drop.setPickUpDelay(10);
                    level.addFreshEntity(drop);
                }
            }
        });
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
        return hasPocketInventory(stack) || isEmpty(stack);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new BackpackInventoryProvider(type.slots());
    }

    // Sync the inventory to the client so the worn backpack's contents are visible there.
    @Override
    public @Nullable CompoundTag getShareTag(ItemStack stack) {
        CompoundTag tag = super.getShareTag(stack);
        CompoundTag result = tag == null ? new CompoundTag() : tag.copy();
        stack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(inventory -> {
            if (inventory instanceof ItemStackHandler handler) {
                result.put(INVENTORY_TAG, handler.serializeNBT());
            }
        });
        return result;
    }

    @Override
    public void readShareTag(ItemStack stack, @Nullable CompoundTag nbt) {
        if (nbt != null && nbt.contains(INVENTORY_TAG)) {
            CompoundTag inventoryTag = nbt.getCompound(INVENTORY_TAG);
            stack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(inventory -> {
                if (inventory instanceof ItemStackHandler handler) {
                    handler.deserializeNBT(inventoryTag);
                }
            });
            nbt = nbt.copy();
            nbt.remove(INVENTORY_TAG);
            if (nbt.isEmpty()) {
                nbt = null;
            }
        }
        super.readShareTag(stack, nbt);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }
}
