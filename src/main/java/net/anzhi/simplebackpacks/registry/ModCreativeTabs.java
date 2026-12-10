package net.anzhi.simplebackpacks.registry;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<CreativeModeTab> BACKPACKS = REGISTRY.register("backpacks", () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.simplebackpacks.backpacks"))
            .icon(() -> ModItems.BACKPACK.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.BACKPACK.get());
                output.accept(ModItems.BIG_BACKPACK.get());
                output.accept(ModItems.ARMORED_BACKPACK.get());
                output.accept(ModItems.ENDER_BACKPACK.get());
                output.accept(ModItems.SHULKER_BACKPACK.get());
                output.accept(ModItems.RAVAGER_LEATHER.get());
            })
            .build());

    private ModCreativeTabs() {
    }
}
