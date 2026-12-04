package net.anzhi.simplebackpacks.registry;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.enchantment.PocketInventoryEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEnchantments {
    public static final DeferredRegister<Enchantment> REGISTRY = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<Enchantment> POCKET_INVENTORY = REGISTRY.register("pocket_inventory", PocketInventoryEnchantment::new);

    private ModEnchantments() {
    }
}
