package net.anzhi.simplebackpacks.registry;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.item.ArmoredBackpackItem;
import net.anzhi.simplebackpacks.item.BackpackItem;
import net.anzhi.simplebackpacks.item.BackpackType;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<BackpackItem> BACKPACK = REGISTRY.register("backpack", () -> new BackpackItem(BackpackType.BASIC));
    public static final RegistryObject<BackpackItem> BIG_BACKPACK = REGISTRY.register("big_backpack", () -> new BackpackItem(BackpackType.BIG));
    public static final RegistryObject<BackpackItem> ARMORED_BACKPACK = REGISTRY.register("armored_backpack", ArmoredBackpackItem::new);
    public static final RegistryObject<BackpackItem> ENDER_BACKPACK = REGISTRY.register("ender_backpack", () -> new BackpackItem(BackpackType.ENDER));
    public static final RegistryObject<Item> RAVAGER_LEATHER = REGISTRY.register("ravager_leather", () -> new Item(new Item.Properties()));

    private ModItems() {
    }
}
