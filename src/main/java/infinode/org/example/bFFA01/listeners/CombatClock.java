package infinode.org.example.bFFA01.listeners;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bumps a generation only when someone's combat flag changes.
 * Scoreboards rescan nametags on a new generation and skip the scan while it stays put.
 */
public final class CombatClock {

    private final ConcurrentHashMap<UUID, Boolean> flags = new ConcurrentHashMap<>();
    private final AtomicInteger generation = new AtomicInteger();

    public Mark note(UUID id, boolean inCombat) {
        if (id == null) {
            return new Mark(false, generation.get());
        }
        Boolean previous = flags.put(id, inCombat);
        boolean changed = previous == null || previous != inCombat;
        int gen = changed ? generation.incrementAndGet() : generation.get();
        return new Mark(changed, gen);
    }

    public void forget(UUID id) {
        if (id != null) {
            flags.remove(id);
        }
    }

    public static boolean rescan(int seen, int generation) {
        return seen != generation;
    }

    public record Mark(boolean changed, int generation) {
    }
}
