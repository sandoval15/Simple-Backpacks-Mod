
package net.anzhi.simplebackpacks.item;


import net.anzhi.simplebackpacks.item.inventory.ArmoredBackpackInventoryCapability;
import net.anzhi.simplebackpacks.world.inventory.ArmoredBackPackInvetoryMenu;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import net.minecraftforge.common.capabilities.ICapabilityProvider;


import top.theillusivec4.curios.api.SlotContext;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import javax.annotation.Nullable;
import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap;

import java.util.UUID;

public class ArmoredBackpackItem extends BackpackItem implements ICurioItem {
	public ArmoredBackpackItem() {
		super();
		slots = 39;
		name = "Armored Backpack";
	}

	public String Model() {
		return "mochila_armadilo.geo.json";
	}

	public String Texture() {
		return "armoredbackpack_texture.png";
	}

	@Override
	public AbstractContainerMenu getGUI(int id, Inventory inventory, FriendlyByteBuf packetBuffer, ItemStack item){
		return new ArmoredBackPackInvetoryMenu(id, inventory, packetBuffer);
	}
	
    @Override
    public Multimap<net.minecraft.world.entity.ai.attributes.Attribute, AttributeModifier> 
    getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        ImmutableMultimap.Builder<net.minecraft.world.entity.ai.attributes.Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        if (slotContext.identifier().equals("back")) {
            builder.put(Attributes.ARMOR, new AttributeModifier(
                UUID.fromString("8eb2b694-1de9-470f-bc0e-0c5918bfaaa5"),
                "Curio armor bonus", 
                6.0,
                AttributeModifier.Operation.ADDITION
            ));
        }

        return builder.build();
    }

	@Override
	public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag compound) {
		return new ArmoredBackpackInventoryCapability();
	}
}
