package net.anzhi.simplebackpacks.registry;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.menu.ArmoredBackpackMenu;
import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.anzhi.simplebackpacks.menu.EnderBackpackMenu;
import net.anzhi.simplebackpacks.menu.ShulkerBackpackMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.MENU_TYPES, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<MenuType<BackpackMenu>> BACKPACK = REGISTRY.register("backpack",
            () -> BackpackMenu.menuType((id, playerInventory, stack, source, type, inventory) ->
                    new BackpackMenu(ModMenus.BACKPACK.get(), id, playerInventory, stack, source, type, inventory)));
    public static final RegistryObject<MenuType<ArmoredBackpackMenu>> ARMORED_BACKPACK = REGISTRY.register("armored_backpack",
            () -> BackpackMenu.menuType((id, playerInventory, stack, source, type, inventory) ->
                    new ArmoredBackpackMenu(id, playerInventory, stack, source, inventory)));
    public static final RegistryObject<MenuType<EnderBackpackMenu>> ENDER_BACKPACK = REGISTRY.register("ender_backpack",
            () -> BackpackMenu.menuType((id, playerInventory, stack, source, type, inventory) ->
                    new EnderBackpackMenu(id, playerInventory, stack, source, inventory)));
    public static final RegistryObject<MenuType<ShulkerBackpackMenu>> SHULKER_BACKPACK = REGISTRY.register("shulker_backpack",
            () -> BackpackMenu.menuType((id, playerInventory, stack, source, type, inventory) ->
                    new ShulkerBackpackMenu(id, playerInventory, stack, source, inventory, null)));

    private ModMenus() {
    }
}
