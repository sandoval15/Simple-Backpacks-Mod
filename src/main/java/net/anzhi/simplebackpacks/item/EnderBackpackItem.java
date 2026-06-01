
package net.anzhi.simplebackpacks.item;

import net.anzhi.simplebackpacks.world.inventory.EnderBackPackInventoryMenu;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import net.minecraftforge.common.capabilities.ICapabilityProvider;


import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;


import javax.annotation.Nullable;

import net.anzhi.simplebackpacks.item.inventory.EnderBackpackInventoryCapability;

public class EnderBackpackItem extends BackpackItem implements ICurioItem {
	public EnderBackpackItem() {
		super();
		slots = 27;
		name = "Ender Backpack";
	}

	public String Model() {
		return "mochila_ender.geo.json";
	}

	public String Texture() {
		return "enderbackpack_texture.png";
	}

	@Override
	public AbstractContainerMenu getGUI(int id, Inventory inventory, FriendlyByteBuf packetBuffer, ItemStack item){
		return new EnderBackPackInventoryMenu(id, inventory, packetBuffer);
	}
	
	@Override
	public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag compound) {
		return new EnderBackpackInventoryCapability();
	}
}
