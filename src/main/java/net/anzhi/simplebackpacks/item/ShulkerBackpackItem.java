package net.anzhi.simplebackpacks.item;

import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.anzhi.simplebackpacks.menu.ShulkerBackpackMenu;
import net.anzhi.simplebackpacks.shulker.ShulkerChunkLoader;
import net.anzhi.simplebackpacks.shulker.ShulkerLink;
import net.anzhi.simplebackpacks.storage.BackpackStorage;
import net.anzhi.simplebackpacks.storage.ShulkerTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Holds nothing itself: it opens the shulker box it is linked to (sneak + right-click on one),
 * in any dimension, loading its chunk while in use. Breaking the shulker breaks the link.
 * Being linked counts as being full: without Pocket Inventory it goes on the back and stays there.
 */
public class ShulkerBackpackItem extends BackpackItem {
    public ShulkerBackpackItem() {
        super(BackpackType.SHULKER);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player == null || !context.isSecondaryUseActive()
                || !(level.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity shulker)) {
            return InteractionResult.PASS;
        }
        if (level.getServer() != null) {
            UUID shulkerId = ShulkerLink.of(shulker).map(ShulkerLink::getOrCreateId).orElse(null);
            if (shulkerId == null) {
                return InteractionResult.FAIL;
            }
            // The chunk must be saved again so the shulker keeps its new id.
            shulker.setChanged();
            BackpackStorage.get(level.getServer()).link(getOrCreateId(context.getItemInHand()),
                    new ShulkerTarget(level.dimension(), pos.immutable(), shulkerId));
            player.displayClientMessage(Component.translatable("message.simplebackpacks.shulker_linked"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void openMenu(ServerPlayer player, ItemStack stack, BackpackMenu.Source source) {
        UUID id = getId(stack);
        BackpackStorage storage = BackpackStorage.get(player.server);
        ShulkerTarget target = id == null ? null : storage.shulkerLink(id);
        if (target == null) {
            player.displayClientMessage(Component.translatable("message.simplebackpacks.shulker_not_linked"), true);
            return;
        }
        ShulkerBoxBlockEntity shulker = findLinkedShulker(player.server, target);
        IItemHandler inventory = shulker == null ? null
                : shulker.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
        if (inventory == null) {
            storage.unlink(id);
            player.displayClientMessage(Component.translatable("message.simplebackpacks.shulker_link_lost"), true);
            return;
        }
        openScreen(player, stack, source,
                (menuId, playerInventory, p) -> new ShulkerBackpackMenu(menuId, playerInventory, stack, source, inventory, shulker));
    }

    /** Loads the shulker's chunk and checks it is still the very shulker the backpack was linked to. */
    private static @Nullable ShulkerBoxBlockEntity findLinkedShulker(MinecraftServer server, ShulkerTarget target) {
        ServerLevel level = server.getLevel(target.dimension());
        if (level == null) {
            return null;
        }
        ShulkerChunkLoader.load(level, new ChunkPos(target.pos()));
        return isSameShulker(level, target) ? (ShulkerBoxBlockEntity) level.getBlockEntity(target.pos()) : null;
    }

    private static boolean isSameShulker(ServerLevel level, ShulkerTarget target) {
        return level.getBlockEntity(target.pos()) instanceof ShulkerBoxBlockEntity shulker
                && ShulkerLink.of(shulker).map(link -> target.shulkerId().equals(link.id())).orElse(false);
    }

    /**
     * Linked counts as full. The link is dropped here if its shulker's chunk is loaded and the shulker
     * is gone; an unloaded one is checked when the backpack is opened.
     */
    @Override
    protected boolean hasContents(MinecraftServer server, ItemStack stack) {
        UUID id = getId(stack);
        BackpackStorage storage = BackpackStorage.get(server);
        ShulkerTarget target = id == null ? null : storage.shulkerLink(id);
        if (target == null) {
            return false;
        }
        ServerLevel level = server.getLevel(target.dimension());
        if (level == null || (level.isLoaded(target.pos()) && !isSameShulker(level, target))) {
            storage.unlink(id);
            return false;
        }
        return true;
    }

    /** No room on the back: instead of dropping anything, the backpack forgets its shulker. */
    @Override
    protected void emptyForInventory(MinecraftServer server, LivingEntity entity, ItemStack stack, UUID id) {
        BackpackStorage.get(server).unlink(id);
        if (entity instanceof Player player) {
            player.displayClientMessage(Component.translatable("message.simplebackpacks.shulker_no_back_slot"), true);
        }
    }
}
