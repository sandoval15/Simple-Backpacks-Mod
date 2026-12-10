package net.anzhi.simplebackpacks.storage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.UUID;

/** The shulker box a shulker backpack is linked to: where it is and which one it must be. */
public record ShulkerTarget(ResourceKey<Level> dimension, BlockPos pos, UUID shulkerId) {
    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Dimension", dimension.location().toString());
        tag.putLong("Pos", pos.asLong());
        tag.putUUID("Shulker", shulkerId);
        return tag;
    }

    static ShulkerTarget load(CompoundTag tag) {
        return new ShulkerTarget(
                ResourceKey.create(Registries.DIMENSION, new ResourceLocation(tag.getString("Dimension"))),
                BlockPos.of(tag.getLong("Pos")),
                tag.getUUID("Shulker"));
    }
}
