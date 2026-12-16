package infinode.org.example.bFFA01.features;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Per-connection kill and death counters. */
public final class SessionBook {

    private final ConcurrentHashMap<UUID, AtomicInteger> kills = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, AtomicInteger> deaths = new ConcurrentHashMap<>();

    public void join(UUID id) {
        if (id == null) {
            return;
        }
        kills.put(id, new AtomicInteger());
        deaths.put(id, new AtomicInteger());
    }

    public void kill(UUID id) {
        if (id == null) {
            return;
        }
        kills.computeIfAbsent(id, ignored -> new AtomicInteger()).incrementAndGet();
    }

    public void death(UUID id) {
        if (id == null) {
            return;
        }
        deaths.computeIfAbsent(id, ignored -> new AtomicInteger()).incrementAndGet();
    }

    public int kills(UUID id) {
        AtomicInteger value = id == null ? null : kills.get(id);
        return value == null ? 0 : value.get();
    }

    public int deaths(UUID id) {
        AtomicInteger value = id == null ? null : deaths.get(id);
        return value == null ? 0 : value.get();
    }

    public void clear(UUID id) {
        if (id == null) {
            return;
        }
        kills.remove(id);
        deaths.remove(id);
    }
}
