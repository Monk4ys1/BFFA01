package infinode.org.example.bFFA01.features;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Caps concurrent tracked blocks per player. {@code max <= 0} means unlimited. */
public final class BuildCap {

    private final ConcurrentHashMap<UUID, AtomicInteger> counts = new ConcurrentHashMap<>();

    public boolean canPlace(UUID id, int amount, int max) {
        if (id == null || amount <= 0 || max <= 0) {
            return true;
        }
        return count(id) + amount <= max;
    }

    public boolean tryPlace(UUID id, int amount, int max) {
        if (id == null || amount <= 0) {
            return true;
        }
        if (max <= 0) {
            counts.computeIfAbsent(id, ignored -> new AtomicInteger()).addAndGet(amount);
            return true;
        }
        AtomicInteger counter = counts.computeIfAbsent(id, ignored -> new AtomicInteger());
        while (true) {
            int current = counter.get();
            if (current + amount > max) {
                return false;
            }
            if (counter.compareAndSet(current, current + amount)) {
                return true;
            }
        }
    }

    public void release(UUID id, int amount) {
        if (id == null || amount <= 0) {
            return;
        }
        AtomicInteger counter = counts.get(id);
        if (counter == null) {
            return;
        }
        while (true) {
            int current = counter.get();
            int next = Math.max(0, current - amount);
            if (counter.compareAndSet(current, next)) {
                if (next == 0) {
                    counts.remove(id, counter);
                }
                return;
            }
        }
    }

    public int count(UUID id) {
        if (id == null) {
            return 0;
        }
        AtomicInteger counter = counts.get(id);
        return counter == null ? 0 : Math.max(0, counter.get());
    }

    public void clear(UUID id) {
        if (id != null) {
            counts.remove(id);
        }
    }

    public void clearAll() {
        counts.clear();
    }
}
