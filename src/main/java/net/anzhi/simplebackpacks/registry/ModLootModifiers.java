package net.anzhi.simplebackpacks.registry;

import com.mojang.serialization.Codec;
import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.loot.AddLootTableModifier;
import net.anzhi.simplebackpacks.loot.ChestLootCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<Codec<AddLootTableModifier>> ADD_LOOT_TABLE = REGISTRY.register("add_loot_table", AddLootTableModifier.CODEC);

    public static final DeferredRegister<LootItemConditionType> CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<LootItemConditionType> CHEST_LOOT = CONDITIONS.register("chest_loot",
            () -> new LootItemConditionType(new ChestLootCondition.JsonSerializer()));

    private ModLootModifiers() {
    }
}
