
/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.anzhi.simplebackpacks.init;

import net.anzhi.simplebackpacks.world.inventory.ArmoredBackPackInvetoryMenu;
import net.anzhi.simplebackpacks.world.inventory.BackPackInventoryMenu;
import net.anzhi.simplebackpacks.world.inventory.BigBackPackInventoryMenu;
import net.anzhi.simplebackpacks.world.inventory.EnderBackPackInventoryMenu;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.common.extensions.IForgeMenuType;

import net.minecraft.world.inventory.MenuType;

import net.anzhi.simplebackpacks.SimplebackpacksMod;

public class SimplebackpacksModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.MENU_TYPES, SimplebackpacksMod.MODID);
	public static final RegistryObject<MenuType<BackPackInventoryMenu>> BACK_PACK_INVENTORY = REGISTRY.register("back_pack_inventory", () -> IForgeMenuType.create(BackPackInventoryMenu::new));
	public static final RegistryObject<MenuType<BigBackPackInventoryMenu>> BIG_BACK_PACK_INVENTORY = REGISTRY.register("big_back_pack_inventory", () -> IForgeMenuType.create(BigBackPackInventoryMenu::new));
	public static final RegistryObject<MenuType<ArmoredBackPackInvetoryMenu>> ARMORED_BACK_PACK_INVETORY = REGISTRY.register("armored_back_pack_invetory", () -> IForgeMenuType.create(ArmoredBackPackInvetoryMenu::new));
	public static final RegistryObject<MenuType<EnderBackPackInventoryMenu>> ENDER_BACK_PACK_INVENTORY = REGISTRY.register("ender_back_pack_inventory", () -> IForgeMenuType.create(EnderBackPackInventoryMenu::new));
}
