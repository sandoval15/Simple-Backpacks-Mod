package net.anzhi.simplebackpacks.storage;

import net.minecraft.world.item.ItemStack;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Detects cloned backpacks (creative middle-click) on the server.
 *
 * Legitimate moves never leave two non-empty stacks with the same id: split/copyAndClear leave
 * the old stack empty. So if two different, non-empty stacks with the same id tick in the same
 * server tick, the second one is a clone. Stacks that stopped ticking (unloaded, moved away)
 * are ignored, so a stale reference can never cause a false positive.
 */
public final class BackpackTracker {
    private record Seen(WeakReference<ItemStack> stack, int tick) {
    }

    private static final Map<UUID, Seen> SEEN = new HashMap<>();

    private BackpackTracker() {
    }

    /** Returns false when the stack is a clone of another backpack ticking right now. */
    public static boolean claim(UUID id, ItemStack stack, int tick) {
        Seen seen = SEEN.get(id);
        if (seen != null && seen.tick() == tick) {
            ItemStack other = seen.stack().get();
            if (other != null && other != stack && !other.isEmpty()) {
                return false;
            }
        }
        SEEN.put(id, new Seen(new WeakReference<>(stack), tick));
        return true;
    }

    public static void clear() {
        SEEN.clear();
    }
}
