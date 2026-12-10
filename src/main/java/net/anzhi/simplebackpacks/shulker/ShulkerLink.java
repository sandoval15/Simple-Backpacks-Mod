package net.anzhi.simplebackpacks.shulker;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

/**
 * Identity of a placed shulker box, attached to its block entity.
 *
 * It is saved with the chunk (Forge writes it under "ForgeCaps"), but breaking the shulker drops it
 * through the vanilla loot table, which only copies the name, lock and contents: the UUID is lost,
 * and so is every backpack link pointing to it.
 */
public final class ShulkerLink {
    public static final Capability<ShulkerLink> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
    public static final ResourceLocation KEY = SimpleBackpacks.id("shulker_link");

    private @Nullable UUID id;

    public static Optional<ShulkerLink> of(ShulkerBoxBlockEntity shulker) {
        return shulker.getCapability(CAPABILITY).resolve();
    }

    public @Nullable UUID id() {
        return id;
    }

    public UUID getOrCreateId() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        return id;
    }

    public void clear() {
        id = null;
    }

    static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final ShulkerLink link = new ShulkerLink();
        private final LazyOptional<ShulkerLink> optional = LazyOptional.of(() -> link);

        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return CAPABILITY.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            if (link.id != null) {
                tag.putUUID("Id", link.id);
            }
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            link.id = tag.hasUUID("Id") ? tag.getUUID("Id") : null;
        }
    }
}
