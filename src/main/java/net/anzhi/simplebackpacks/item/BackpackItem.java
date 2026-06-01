
package net.anzhi.simplebackpacks.item;
import net.anzhi.simplebackpacks.procedures.SoltarObjetosProcedure;
import net.anzhi.simplebackpacks.world.inventory.BackPackInventoryMenu;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ForgeCapabilities;


import top.theillusivec4.curios.api.SlotContext;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.anzhi.simplebackpacks.init.SimplebackpacksModEnchantments;


import net.anzhi.simplebackpacks.item.inventory.BackpackInventoryCapability;

import javax.annotation.Nullable;

import io.netty.buffer.Unpooled;

import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.animation.AnimatableManager;

public class BackpackItem extends Item implements ICurioItem,GeoItem  {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	public int slots = 27;
	public String name = "Backpack";
	
	public BackpackItem() {
		super(new Item.Properties().stacksTo(1).rarity(Rarity.COMMON));
	}

	public String Model() {
		return "mochila_basic.geo.json";
	}

	public String Texture() {
		return "backpack_texture.png";
	}

	public boolean isEmpty(ItemStack stack) {
		ItemStackHandler inventory = new ItemStackHandler(slots);
     	stack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(capability -> {
            if (capability instanceof ItemStackHandler itemHandler) {
                inventory.deserializeNBT(itemHandler.serializeNBT());
            }
        });

        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
	}

	public void MostrarGUI(Level world, Player entity, InteractionHand hand,ItemStack item){
		if (entity instanceof ServerPlayer serverPlayer) {
			NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
				@Override
				public Component getDisplayName() {
					return Component.literal(name);
				}

				@Override
				public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
					FriendlyByteBuf packetBuffer = new FriendlyByteBuf(Unpooled.buffer());
					packetBuffer.writeBlockPos(entity.blockPosition());
					packetBuffer.writeByte(hand == InteractionHand.MAIN_HAND ? 0 : 1);
					return getGUI(id, inventory, packetBuffer, item);
				}
			}, buf -> {
				buf.writeBlockPos(entity.blockPosition());
				buf.writeByte(hand == InteractionHand.MAIN_HAND ? 0 : 1);
			});
		}
	}

	public AbstractContainerMenu getGUI(int id, Inventory inventory, FriendlyByteBuf packetBuffer, ItemStack item){
		return new BackPackInventoryMenu(id, inventory, packetBuffer);
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
		ItemStack itemstack = ar.getObject();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
        if (EnchantmentHelper.getItemEnchantmentLevel(SimplebackpacksModEnchantments.POCKET_INVENTORY.get(), itemstack) != 0){
        	MostrarGUI(world,entity,InteractionHand.OFF_HAND,itemstack);
        }
		return ar;
	}


	@Override
    public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(itemstack, world, entity, slot, selected);
        SoltarObjetosProcedure.execute(world, entity.getX(), entity.getY(), entity.getZ(), entity, itemstack);
    }
    
    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
        ItemStackHandler inventory = new ItemStackHandler(slots);
        if (EnchantmentHelper.getItemEnchantmentLevel(SimplebackpacksModEnchantments.POCKET_INVENTORY.get(), stack) != 0){
        	return true;
        }
        stack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(capability -> {
            if (capability instanceof ItemStackHandler itemHandler) {
                inventory.deserializeNBT(itemHandler.serializeNBT());
            }
        });

        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

	@Override
	public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag compound) {
		return new BackpackInventoryCapability();
	}
	
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public CompoundTag getShareTag(ItemStack stack) {
		CompoundTag nbt = super.getShareTag(stack);
		if (nbt != null)
			stack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> nbt.put("Inventory", ((ItemStackHandler) capability).serializeNBT()));
		return nbt;
	}

	@Override
	public void readShareTag(ItemStack stack, @Nullable CompoundTag nbt) {
		super.readShareTag(stack, nbt);
		if (nbt != null)
			stack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> ((ItemStackHandler) capability).deserializeNBT((CompoundTag) nbt.get("Inventory")));
	}
}