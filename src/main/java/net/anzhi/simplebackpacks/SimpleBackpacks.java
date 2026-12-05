package net.anzhi.simplebackpacks;

import net.anzhi.simplebackpacks.network.ModNetwork;
import net.anzhi.simplebackpacks.registry.ModCreativeTabs;
import net.anzhi.simplebackpacks.registry.ModEnchantments;
import net.anzhi.simplebackpacks.registry.ModItems;
import net.anzhi.simplebackpacks.registry.ModLootModifiers;
import net.anzhi.simplebackpacks.registry.ModMenus;
import net.anzhi.simplebackpacks.registry.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.SlotTypePreset;

@Mod(SimpleBackpacks.MOD_ID)
public class SimpleBackpacks {
    public static final String MOD_ID = "simplebackpacks";

    public SimpleBackpacks() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.REGISTRY.register(modBus);
        ModMenus.REGISTRY.register(modBus);
        ModSounds.REGISTRY.register(modBus);
        ModEnchantments.REGISTRY.register(modBus);
        ModCreativeTabs.REGISTRY.register(modBus);
        ModLootModifiers.REGISTRY.register(modBus);
        ModLootModifiers.CONDITIONS.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(this::enqueueIMC);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }

    @SuppressWarnings("removal")
    private void enqueueIMC(InterModEnqueueEvent event) {
        InterModComms.sendTo(CuriosApi.MODID, SlotTypeMessage.REGISTER_TYPE,
                () -> SlotTypePreset.BACK.getMessageBuilder().size(1).build());
    }
}
