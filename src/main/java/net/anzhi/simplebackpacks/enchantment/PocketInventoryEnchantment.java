
package net.anzhi.simplebackpacks.enchantment;

import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;

import net.anzhi.simplebackpacks.init.SimplebackpacksModItems;

public class PocketInventoryEnchantment extends Enchantment {
	public PocketInventoryEnchantment(EquipmentSlot... slots) {
		super(Enchantment.Rarity.VERY_RARE, EnchantmentCategory.BREAKABLE, slots);
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack itemstack) {
		return Ingredient.of(new ItemStack(SimplebackpacksModItems.BACKPACK.get()), new ItemStack(SimplebackpacksModItems.BIG_BACKPACK.get()), new ItemStack(SimplebackpacksModItems.ARMORED_BACKPACK.get()),
				new ItemStack(SimplebackpacksModItems.ENDER_BACKPACK.get())).test(itemstack);
	}

	@Override
	public boolean isTreasureOnly() {
		return true;
	}

	@Override
	public boolean isDiscoverable() {
		return false;
	}

	@Override
	public boolean isTradeable() {
		return false;
	}
}
