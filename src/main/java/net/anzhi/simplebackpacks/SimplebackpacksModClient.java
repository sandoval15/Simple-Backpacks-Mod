package net.anzhi.simplebackpacks;

import net.anzhi.simplebackpacks.init.SimplebackpacksModItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

@Mod.EventBusSubscriber(
    modid = "simplebackpacks",
    bus = Mod.EventBusSubscriber.Bus.MOD,
    value = Dist.CLIENT
)
public class SimplebackpacksModClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CuriosRendererRegistry.register(
                SimplebackpacksModItems.BACKPACK.get(),
                BackpackRenderer::new
            );
        });
        event.enqueueWork(() -> {
            CuriosRendererRegistry.register(
                SimplebackpacksModItems.ARMORED_BACKPACK.get(),
                ArmoredBackpackRenderer::new
            );
        });
        event.enqueueWork(() -> {
            CuriosRendererRegistry.register(
                SimplebackpacksModItems.BIG_BACKPACK.get(),
                BigBackpackRenderer::new
            );
        });
        event.enqueueWork(() -> {
            CuriosRendererRegistry.register(
                SimplebackpacksModItems.ENDER_BACKPACK.get(),
                EnderBackpackRenderer::new
            );
        });
    }
}
