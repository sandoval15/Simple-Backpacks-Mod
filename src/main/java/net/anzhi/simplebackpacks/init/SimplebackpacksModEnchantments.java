
/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.anzhi.simplebackpacks.init;

import net.anzhi.simplebackpacks.enchantment.PocketInventoryEnchantment;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.enchantment.Enchantment;

import net.anzhi.simplebackpacks.SimplebackpacksMod;

public class SimplebackpacksModEnchantments {
	public static final DeferredRegister<Enchantment> REGISTRY = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, SimplebackpacksMod.MODID);
	public static final RegistryObject<Enchantment> POCKET_INVENTORY = REGISTRY.register("pocket_inventory", () -> new PocketInventoryEnchantment());
}
