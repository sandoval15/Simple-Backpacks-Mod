
/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.anzhi.simplebackpacks.init;

import net.anzhi.simplebackpacks.network.OpenBackpackButtonMessage;
import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;

import net.anzhi.simplebackpacks.SimplebackpacksMod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class SimplebackpacksModKeyMappings {
	public static final KeyMapping OPEN_BACKPACK_BUTTON = new KeyMapping("key.simplebackpacks.open_backpack_button", GLFW.GLFW_KEY_B, "key.categories.ui") {
		private boolean isDownOld = false;

		@Override
		public void setDown(boolean isDown) {
			super.setDown(isDown);
			if (isDownOld != isDown && isDown) {
				SimplebackpacksMod.PACKET_HANDLER.sendToServer(new OpenBackpackButtonMessage(0, 0));
				OpenBackpackButtonMessage.pressAction(Minecraft.getInstance().player, 0, 0);
			}
			isDownOld = isDown;
		}
	};

	@SubscribeEvent
	public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(OPEN_BACKPACK_BUTTON);
	}

	@Mod.EventBusSubscriber({Dist.CLIENT})
	public static class KeyEventListener {
		@SubscribeEvent
		public static void onClientTick(TickEvent.ClientTickEvent event) {
			if (Minecraft.getInstance().screen == null) {
				OPEN_BACKPACK_BUTTON.consumeClick();
			}
		}
	}
}
