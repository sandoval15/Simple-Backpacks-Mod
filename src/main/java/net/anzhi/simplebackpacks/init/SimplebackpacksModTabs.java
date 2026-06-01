
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.anzhi.simplebackpacks.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import net.anzhi.simplebackpacks.SimplebackpacksMod;

public class SimplebackpacksModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SimplebackpacksMod.MODID);
	public static final RegistryObject<CreativeModeTab> BACKPACKS = REGISTRY.register("backpacks",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.simplebackpacks.backpacks")).icon(() -> new ItemStack(SimplebackpacksModItems.BACKPACK.get())).displayItems((parameters, tabData) -> {
				tabData.accept(SimplebackpacksModItems.BACKPACK.get());
				tabData.accept(SimplebackpacksModItems.BIG_BACKPACK.get());
				tabData.accept(SimplebackpacksModItems.ARMORED_BACKPACK.get());
				tabData.accept(SimplebackpacksModItems.ENDER_BACKPACK.get());
				tabData.accept(SimplebackpacksModItems.RAVAGER_LEATHER.get());
			})

					.build());
}
