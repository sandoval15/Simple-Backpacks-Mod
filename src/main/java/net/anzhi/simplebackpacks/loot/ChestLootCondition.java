package net.anzhi.simplebackpacks.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.anzhi.simplebackpacks.registry.ModLootModifiers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

/**
 * Passes when the loot being generated comes from a chest loot table, from any mod.
 * By convention (vanilla and most mods) those tables live under {@code <namespace>:chests/...}.
 */
public class ChestLootCondition implements LootItemCondition {
    public static final ChestLootCondition INSTANCE = new ChestLootCondition();
    private static final String CHEST_TABLES_PREFIX = "chests/";

    private ChestLootCondition() {
    }

    @Override
    public LootItemConditionType getType() {
        return ModLootModifiers.CHEST_LOOT.get();
    }

    @Override
    public boolean test(LootContext context) {
        ResourceLocation table = context.getQueriedLootTableId();
        return table != null && table.getPath().startsWith(CHEST_TABLES_PREFIX);
    }

    public static class JsonSerializer implements Serializer<ChestLootCondition> {
        @Override
        public void serialize(JsonObject json, ChestLootCondition condition, JsonSerializationContext context) {
        }

        @Override
        public ChestLootCondition deserialize(JsonObject json, JsonDeserializationContext context) {
            return INSTANCE;
        }
    }
}
