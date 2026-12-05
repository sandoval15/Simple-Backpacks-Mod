package net.anzhi.simplebackpacks.registry;

import com.mojang.serialization.Codec;
import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.loot.AddLootTableModifier;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<Codec<AddLootTableModifier>> ADD_LOOT_TABLE = REGISTRY.register("add_loot_table", AddLootTableModifier.CODEC);

    private ModLootModifiers() {
    }
}
