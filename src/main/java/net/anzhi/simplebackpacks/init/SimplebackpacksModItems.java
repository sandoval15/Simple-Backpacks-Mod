
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.anzhi.simplebackpacks.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.Item;

import net.anzhi.simplebackpacks.item.RavagerLeatherItem;
import net.anzhi.simplebackpacks.item.EnderBackpackItem;
import net.anzhi.simplebackpacks.item.BigBackpackItem;
import net.anzhi.simplebackpacks.item.BackpackItem;
import net.anzhi.simplebackpacks.item.ArmoredBackpackItem;
import net.anzhi.simplebackpacks.SimplebackpacksMod;

public class SimplebackpacksModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, SimplebackpacksMod.MODID);
	public static final RegistryObject<Item> BACKPACK = REGISTRY.register("backpack", () -> new BackpackItem());
	public static final RegistryObject<Item> BIG_BACKPACK = REGISTRY.register("big_backpack", () -> new BigBackpackItem());
	public static final RegistryObject<Item> ARMORED_BACKPACK = REGISTRY.register("armored_backpack", () -> new ArmoredBackpackItem());
	public static final RegistryObject<Item> RAVAGER_LEATHER = REGISTRY.register("ravager_leather", () -> new RavagerLeatherItem());
	public static final RegistryObject<Item> ENDER_BACKPACK = REGISTRY.register("ender_backpack", () -> new EnderBackpackItem());
	// Start of user code block custom items
	// End of user code block custom items
}
