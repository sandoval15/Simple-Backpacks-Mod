
package net.anzhi.simplebackpacks.item;

import net.anzhi.simplebackpacks.world.inventory.BigBackPackInventoryMenu;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import net.minecraftforge.common.capabilities.ICapabilityProvider;


import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;


import javax.annotation.Nullable;

import net.anzhi.simplebackpacks.item.inventory.BigBackpackInventoryCapability;

public class BigBackpackItem extends BackpackItem implements ICurioItem {
	public BigBackpackItem() {
		super();
		slots = 54;
		name = "Big Backpack";
	}

	public String Model() {
		return "mochila_ravager.geo.json";
	}

	public String Texture() {
		return "bigbackpack_texture.png";
	}

	@Override
	public AbstractContainerMenu getGUI(int id, Inventory inventory, FriendlyByteBuf packetBuffer, ItemStack item){
		return new BigBackPackInventoryMenu(id, inventory, packetBuffer);
	}
	
	@Override
	public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag compound) {
		return new BigBackpackInventoryCapability();
	}
}
