
package net.anzhi.simplebackpacks.world.inventory;


import net.anzhi.simplebackpacks.procedures.SonidoMochilaProcedure;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.BlockPos;
import top.theillusivec4.curios.api.CuriosApi;
import net.minecraft.world.inventory.MenuType;

import net.anzhi.simplebackpacks.init.SimplebackpacksModMenus;
import net.anzhi.simplebackpacks.init.SimplebackpacksModItems;
import net.anzhi.simplebackpacks.item.BackpackItem;
import net.anzhi.simplebackpacks.BackpackSlot;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;

public class EnderBackPackInventoryMenu extends AbstractContainerMenu implements Supplier<Map<Integer, Slot>> {
public final static HashMap<String, Object> guistate = new HashMap<>();
	public Level world = null;
	public Player entity;
	public ItemStack item = ItemStack.EMPTY;
	public BackpackItem backpack = null;
	public int x, y, z;
	private ContainerLevelAccess access = ContainerLevelAccess.NULL;
	public IItemHandler internal;
	public final Map<Integer, Slot> customSlots = new HashMap<>();
	private boolean bound = false;
	private Supplier<Boolean> boundItemMatcher = null;
	private Entity boundEntity = null;
	private BlockEntity boundBlockEntity = null;

	public String sound;
	public int InvStart;
	public Item back;
	{
		InvStart = 141;
		sound = "block.ender_chest.open";
		back = SimplebackpacksModItems.ENDER_BACKPACK.get();
	}

	public EnderBackPackInventoryMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
		super(getMenu(), id);

		this.entity = inv.player;
		this.world = inv.player.level();
		
		CuriosApi.getCuriosHelper().findCurios(entity, back).forEach(item -> {
			this.item = item.stack();
		});
		if (this.item.getItem() instanceof BackpackItem b)
			backpack = b;
		BlockPos pos = null;
		if (extraData != null) {
			pos = extraData.readBlockPos();
			this.x = pos.getX();
			this.y = pos.getY();
			this.z = pos.getZ();
			access = ContainerLevelAccess.create(world, pos);
		}
		if (pos != null) {
			if (extraData.readableBytes() == 1) { // bound to item
				byte hand = extraData.readByte();
				if (hand == 1){
					ItemStack it = this.entity.getMainHandItem().getItem() != null ? this.entity.getMainHandItem() : this.entity.getOffhandItem();
					if (it.getItem() instanceof BackpackItem b)
						backpack = b;
				}
				
				this.internal = new ItemStackHandler(backpack.slots);

				ItemStack itemstack = hand == 0 ? this.item : this.entity.getMainHandItem().getItem() != null ? this.entity.getMainHandItem() : this.entity.getOffhandItem();
				this.boundItemMatcher = () -> itemstack == (hand == 0 ? this.item : this.entity.getMainHandItem().getItem() != null ? this.entity.getMainHandItem() : this.entity.getOffhandItem());
				itemstack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
					this.internal = capability;
					this.bound = true;
				});
			} else if (extraData.readableBytes() > 1) { // bound to entity
				this.internal = new ItemStackHandler(backpack.slots);
				extraData.readByte(); // drop padding
				boundEntity = world.getEntity(extraData.readVarInt());
				if (boundEntity != null)
					boundEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
						this.internal = capability;
						this.bound = true;
					});
			} else { // might be bound to block
				this.internal = new ItemStackHandler(backpack.slots);
				boundBlockEntity = this.world.getBlockEntity(pos);
				if (boundBlockEntity != null)
					boundBlockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
						this.internal = capability;
						this.bound = true;
					});
			}
		}
		GenerateSlots(internal);
		GenerarInventario(inv);
		SonidoMochilaProcedure.execute(world, entity, sound, 0.25F, 1.0F);
	}

	protected static MenuType getMenu(){
		return SimplebackpacksModMenus.ENDER_BACK_PACK_INVENTORY.get();
	}
	
	public void GenerateSlots(IItemHandler internal){
		int slotid = 0;
		for (int si = 0; si < 3; ++si)
			for (int sj = 0; sj < 9; ++sj){
				this.customSlots.put(slotid, this.addSlot(new BackpackSlot(internal, slotid, 8 + 18*sj, 18 + 18*si)));
				slotid++;
			}
		int enderslotid = 0;
		for (int si = 3; si < 6; ++si)
			for (int sj = 0; sj < 9; ++sj){
				this.customSlots.put(slotid, this.addSlot(new Slot(this.entity.getEnderChestInventory(),enderslotid , 8 + sj * 18,18 + si * 18)));
				slotid++;
				enderslotid++;
			}
	}

	public void GenerarInventario(Inventory inv){
		for (int si = 0; si < 3; ++si)
			for (int sj = 0; sj < 9; ++sj)
				this.addSlot(new Slot(inv, sj + (si + 1) * 9, 0 + 8 + sj * 18, 0 + InvStart + si * 18));
		for (int si = 0; si < 9; ++si)
			this.addSlot(new Slot(inv, si, 0 + 8 + si * 18, 0 + InvStart + 58));		
	}

	@Override
	public boolean stillValid(Player player) {
		if (this.bound) {
			if (this.boundItemMatcher != null)
				return this.boundItemMatcher.get();
			else if (this.boundBlockEntity != null)
				return AbstractContainerMenu.stillValid(this.access, player, this.boundBlockEntity.getBlockState().getBlock());
			else if (this.boundEntity != null)
				return this.boundEntity.isAlive();
		}
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		ItemStack itemstack = ItemStack.EMPTY;
		Slot slot = (Slot) this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack itemstack1 = slot.getItem();
			itemstack = itemstack1.copy();
			if (index < 0) {
				if (!this.moveItemStackTo(itemstack1, 0, this.slots.size(), true))
					return ItemStack.EMPTY;
				slot.onQuickCraft(itemstack1, itemstack);
			} else if (!this.moveItemStackTo(itemstack1, 0, 0, false)) {
				if (index < 0 + backpack.slots*2) {
					if (!this.moveItemStackTo(itemstack1, 0 + backpack.slots*2, this.slots.size(), true))
						return ItemStack.EMPTY;
				} else {
					if (!this.moveItemStackTo(itemstack1, 0, 0 + backpack.slots*2, false))
						return ItemStack.EMPTY;
				}
				return ItemStack.EMPTY;
			}
			if (itemstack1.getCount() == 0)
				slot.set(ItemStack.EMPTY);
			else
				slot.setChanged();
			if (itemstack1.getCount() == itemstack.getCount())
				return ItemStack.EMPTY;
			slot.onTake(playerIn, itemstack1);
		}
		return itemstack;
	}

	@Override
	protected boolean moveItemStackTo(ItemStack p_38904_, int p_38905_, int p_38906_, boolean p_38907_) {
		boolean flag = false;
		int i = p_38905_;
		if (p_38907_) {
			i = p_38906_ - 1;
		}
		if (p_38904_.isStackable()) {
			while (!p_38904_.isEmpty()) {
				if (p_38907_) {
					if (i < p_38905_) {
						break;
					}
				} else if (i >= p_38906_) {
					break;
				}
				Slot slot = this.slots.get(i);
				ItemStack itemstack = slot.getItem();
				if (slot.mayPlace(itemstack) && !itemstack.isEmpty() && ItemStack.isSameItemSameTags(p_38904_, itemstack)) {
					int j = itemstack.getCount() + p_38904_.getCount();
					int maxSize = Math.min(slot.getMaxStackSize(), p_38904_.getMaxStackSize());
					if (j <= maxSize) {
						p_38904_.setCount(0);
						itemstack.setCount(j);
						slot.set(itemstack);
						flag = true;
					} else if (itemstack.getCount() < maxSize) {
						p_38904_.shrink(maxSize - itemstack.getCount());
						itemstack.setCount(maxSize);
						slot.set(itemstack);
						flag = true;
					}
				}
				if (p_38907_) {
					--i;
				} else {
					++i;
				}
			}
		}
		if (!p_38904_.isEmpty()) {
			if (p_38907_) {
				i = p_38906_ - 1;
			} else {
				i = p_38905_;
			}
			while (true) {
				if (p_38907_) {
					if (i < p_38905_) {
						break;
					}
				} else if (i >= p_38906_) {
					break;
				}
				Slot slot1 = this.slots.get(i);
				ItemStack itemstack1 = slot1.getItem();
				if (itemstack1.isEmpty() && slot1.mayPlace(p_38904_)) {
					if (p_38904_.getCount() > slot1.getMaxStackSize()) {
						slot1.setByPlayer(p_38904_.split(slot1.getMaxStackSize()));
					} else {
						slot1.setByPlayer(p_38904_.split(p_38904_.getCount()));
					}
					slot1.setChanged();
					flag = true;
					break;
				}
				if (p_38907_) {
					--i;
				} else {
					++i;
				}
			}
		}
		return flag;
	}

	@Override
	public void removed(Player playerIn) {
		super.removed(playerIn);
		SonidoMochilaProcedure.execute(world, entity, sound, 0.25F, 1.0F);
		if (!bound && playerIn instanceof ServerPlayer serverPlayer) {
			if (!serverPlayer.isAlive() || serverPlayer.hasDisconnected()) {
				for (int j = 0; j < internal.getSlots(); ++j) {
					playerIn.drop(internal.extractItem(j, internal.getStackInSlot(j).getCount(), false), false);
				}
			} else {
				for (int i = 0; i < internal.getSlots(); ++i) {
					playerIn.getInventory().placeItemBackInInventory(internal.extractItem(i, internal.getStackInSlot(i).getCount(), false));
				}
			}
		}
	}

	public Map<Integer, Slot> get() {
		return customSlots;
	}
}