package net.anzhi.simplebackpacks.procedures;

import top.theillusivec4.curios.api.CuriosApi;

import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.anzhi.simplebackpacks.item.BackpackItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.anzhi.simplebackpacks.init.SimplebackpacksModEnchantments;
import net.minecraftforge.items.IItemHandler;

import java.util.concurrent.atomic.AtomicReference;
import java.util.Optional;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import net.minecraftforge.common.util.LazyOptional;

public class SoltarObjetosProcedure {
	public static boolean execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return false;
		double i = 0;
		if (entity instanceof LivingEntity lv ? CuriosApi.getCuriosHelper().findEquippedCurio(itemstack.getItem(), lv).isPresent() : false) {
			return true;
		} else {
		if (itemstack.getItem() instanceof BackpackItem back && EnchantmentHelper.getItemEnchantmentLevel(SimplebackpacksModEnchantments.POCKET_INVENTORY.get(), itemstack) == 0){

			if (entity instanceof LivingEntity lv && !back.isEmpty(itemstack)) {
				LazyOptional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(lv);

				if (curiosOpt.isPresent()) {
    				ICuriosItemHandler curios = curiosOpt.orElseThrow(() -> new IllegalStateException("Curios missing"));

    				Optional<ICurioStacksHandler> stacksOpt = curios.getStacksHandler("back");

    				if (stacksOpt.isPresent()) {
        				ICurioStacksHandler stacks = stacksOpt.get();
        				IItemHandler handler = stacks.getStacks();

        				if (handler.getStackInSlot(0).isEmpty()) {
        					ItemStack copy = itemstack.copy();
                    		copy.setCount(1);
                    		handler.insertItem(0, copy, false);
                    		itemstack.shrink(1);
        					return true;
        				}
    				}
				}
			}
			
			for (int index0 = 0; index0 < back.slots; index0++) {
				if (!((new Object() {
					public ItemStack getItemStack(int sltid, ItemStack _isc) {
						AtomicReference<ItemStack> _retval = new AtomicReference<>(ItemStack.EMPTY);
						_isc.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
							_retval.set(capability.getStackInSlot(sltid).copy());
						});
						return _retval.get();
					}
				}.getItemStack((int) i, itemstack)).getItem() == ItemStack.EMPTY.getItem())) {
					if (world instanceof ServerLevel _level) {
						ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, (new Object() {
							public ItemStack getItemStack(int sltid, ItemStack _isc) {
								AtomicReference<ItemStack> _retval = new AtomicReference<>(ItemStack.EMPTY);
								_isc.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
									_retval.set(capability.getStackInSlot(sltid).copy());
								});
								return _retval.get();
							}
						}.getItemStack((int) i, itemstack)));
						entityToSpawn.setPickUpDelay(10);
						_level.addFreshEntity(entityToSpawn);
					}
					{
						ItemStack _isc = itemstack;
						final ItemStack _setstack = ItemStack.EMPTY.copy();
						final int _sltid = (int) i;
						_setstack.setCount(1);
						_isc.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
							if (capability instanceof IItemHandlerModifiable itemHandlerModifiable) {
								itemHandlerModifiable.setStackInSlot(_sltid, _setstack);
							}
						});
					}
				}
				i = i + 1;
			}
		}
}
		return false;
	}
}
