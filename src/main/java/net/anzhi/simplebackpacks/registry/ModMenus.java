package net.anzhi.simplebackpacks.registry;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.MENU_TYPES, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<MenuType<BackpackMenu>> BACKPACK = REGISTRY.register("backpack", () -> IForgeMenuType.create(BackpackMenu::fromNetwork));

    private ModMenus() {
    }
}
