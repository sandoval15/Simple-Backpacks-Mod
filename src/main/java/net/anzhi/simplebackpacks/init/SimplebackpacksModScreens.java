
/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.anzhi.simplebackpacks.init;

import net.anzhi.simplebackpacks.client.gui.ArmoredBackPackInvetoryScreen;
import net.anzhi.simplebackpacks.client.gui.BackPackInventoryScreen;
import net.anzhi.simplebackpacks.client.gui.BigBackPackInventoryScreen;
import net.anzhi.simplebackpacks.client.gui.EnderBackPackInventoryScreen;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.gui.screens.MenuScreens;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class SimplebackpacksModScreens {
	@SubscribeEvent
	public static void clientLoad(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			MenuScreens.register(SimplebackpacksModMenus.BACK_PACK_INVENTORY.get(), BackPackInventoryScreen::new);
			MenuScreens.register(SimplebackpacksModMenus.BIG_BACK_PACK_INVENTORY.get(), BigBackPackInventoryScreen::new);
			MenuScreens.register(SimplebackpacksModMenus.ARMORED_BACK_PACK_INVETORY.get(), ArmoredBackPackInvetoryScreen::new);
			MenuScreens.register(SimplebackpacksModMenus.ENDER_BACK_PACK_INVENTORY.get(), EnderBackPackInventoryScreen::new);
		});
	}
}
