package net.anzhi.simplebackpacks.shulker;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

import java.util.Comparator;

/**
 * Keeps a linked shulker's chunk loaded like a nether portal does: the chunk and its neighbours
 * tick (redstone, hoppers, entities), so farms around the shulker keep working while it is in use.
 */
public final class ShulkerChunkLoader {
    /** How long the chunk stays loaded after the last refresh: a few seconds after closing the menu. */
    private static final int LINGER_TICKS = 100;
    /** Same radius as the portal ticket: 3x3 chunks entity-ticking around the shulker. */
    private static final int RADIUS = 3;

    private static final TicketType<ChunkPos> TICKET = TicketType.create(
            "simplebackpacks_shulker_backpack", Comparator.comparingLong(ChunkPos::toLong), LINGER_TICKS);

    private ShulkerChunkLoader() {
    }

    /**
     * Adds or refreshes the ticket. Re-adding an existing ticket only resets its timeout, so this is
     * called every tick while the menu is open and the chunk unloads {@link #LINGER_TICKS} after closing.
     */
    public static void keepLoaded(ServerLevel level, ChunkPos chunk) {
        level.getChunkSource().addRegionTicket(TICKET, chunk, RADIUS, chunk);
    }

    /**
     * Loads only the shulker's chunk synchronously, then adds the ticket. The other way round,
     * getChunk would also process the new ticket and block the server until the whole 7x7 area
     * was entity-ticking (over a second for an unloaded area); after it, the area loads in the
     * background over the next ticks, like a portal's.
     */
    public static void load(ServerLevel level, ChunkPos chunk) {
        level.getChunk(chunk.x, chunk.z);
        keepLoaded(level, chunk);
    }
}
