package net.anzhi.simplebackpacks.shulker;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.item.BackpackItem;
import net.anzhi.simplebackpacks.storage.BackpackTracker;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.item.ItemExpireEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class ShulkerEvents {
    private ShulkerEvents() {
    }

    @Mod.EventBusSubscriber(modid = SimpleBackpacks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent
        public static void registerCapabilities(RegisterCapabilitiesEvent event) {
            event.register(ShulkerLink.class);
        }
    }

    @Mod.EventBusSubscriber(modid = SimpleBackpacks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeEvents {
        @SubscribeEvent
        public static void attachShulkerLink(AttachCapabilitiesEvent<BlockEntity> event) {
            if (event.getObject() instanceof ShulkerBoxBlockEntity) {
                event.addCapability(ShulkerLink.KEY, new ShulkerLink.Provider());
            }
        }

        /*
         * Creative mode can carry the UUID into an item (breaking a non-empty shulker, ctrl + pick block).
         * A freshly placed shulker is never linked, whatever its item carried.
         */
        @SubscribeEvent
        public static void clearLinkOnPlace(BlockEvent.EntityPlaceEvent event) {
            if (event.getLevel().getBlockEntity(event.getPos()) instanceof ShulkerBoxBlockEntity shulker) {
                ShulkerLink.of(shulker).ifPresent(ShulkerLink::clear);
            }
        }

        /** A despawning backpack counts as destroyed: it drops its contents like one burnt in lava. */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void dropContentsOnExpire(ItemExpireEvent event) {
            if (event.getEntity().getItem().getItem() instanceof BackpackItem backpack) {
                backpack.onDestroyed(event.getEntity());
            }
        }

        @SubscribeEvent
        public static void clearTracker(ServerStoppedEvent event) {
            BackpackTracker.clear();
        }
    }
}
