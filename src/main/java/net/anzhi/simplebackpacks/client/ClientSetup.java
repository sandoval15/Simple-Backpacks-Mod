package net.anzhi.simplebackpacks.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.item.BackpackItem;
import net.anzhi.simplebackpacks.menu.ArmoredBackpackMenu;
import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.anzhi.simplebackpacks.menu.EnderBackpackMenu;
import net.anzhi.simplebackpacks.menu.ShulkerBackpackMenu;
import net.anzhi.simplebackpacks.network.ModNetwork;
import net.anzhi.simplebackpacks.network.OpenBackpackPacket;
import net.anzhi.simplebackpacks.registry.ModItems;
import net.anzhi.simplebackpacks.registry.ModMenus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

public final class ClientSetup {
    public static final KeyMapping OPEN_BACKPACK = new KeyMapping("key.simplebackpacks.open_backpack_button",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.ui");

    private ClientSetup() {
    }

    @Mod.EventBusSubscriber(modid = SimpleBackpacks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                MenuScreens.register(ModMenus.BACKPACK.get(), BackpackScreen<BackpackMenu>::new);
                MenuScreens.register(ModMenus.ARMORED_BACKPACK.get(), BackpackScreen<ArmoredBackpackMenu>::new);
                MenuScreens.register(ModMenus.ENDER_BACKPACK.get(), BackpackScreen<EnderBackpackMenu>::new);
                MenuScreens.register(ModMenus.SHULKER_BACKPACK.get(), BackpackScreen<ShulkerBackpackMenu>::new);
                ModItems.REGISTRY.getEntries().forEach(item -> {
                    if (item.get() instanceof BackpackItem) {
                        CuriosRendererRegistry.register(item.get(), BackpackRenderer::new);
                    }
                });
            });
        }

        @SubscribeEvent
        public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(OPEN_BACKPACK);
        }
    }

    @Mod.EventBusSubscriber(modid = SimpleBackpacks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            while (OPEN_BACKPACK.consumeClick()) {
                if (minecraft.player != null && minecraft.screen == null) {
                    ModNetwork.CHANNEL.sendToServer(new OpenBackpackPacket());
                }
            }
        }
    }
}
