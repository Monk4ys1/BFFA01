package infinode.org.example.bFFA01.features;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Session and lifetime playtime in whole seconds. */
public final class PlayClock {

    private final ConcurrentHashMap<UUID, Long> joinedAt = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Long> storedSeconds = new ConcurrentHashMap<>();

    public void join(UUID id, long nowMillis) {
        if (id == null) {
            return;
        }
        joinedAt.put(id, nowMillis);
    }

    public long leave(UUID id, long nowMillis) {
        if (id == null) {
            return 0L;
        }
        Long start = joinedAt.remove(id);
        if (start == null) {
            return 0L;
        }
        long session = Math.max(0L, (nowMillis - start) / 1_000L);
        storedSeconds.merge(id, session, Long::sum);
        return session;
    }

    public void addStored(UUID id, long seconds) {
        if (id == null || seconds <= 0L) {
            return;
        }
        storedSeconds.merge(id, seconds, Long::sum);
    }

    public long totalSeconds(UUID id, long nowMillis) {
        if (id == null) {
            return 0L;
        }
        long stored = storedSeconds.getOrDefault(id, 0L);
        Long start = joinedAt.get(id);
        if (start == null) {
            return stored;
        }
        return stored + Math.max(0L, (nowMillis - start) / 1_000L);
    }

    public Map<UUID, Long> storedSnapshot() {
        return new HashMap<>(storedSeconds);
    }

    public void clear(UUID id) {
        if (id == null) {
            return;
        }
        joinedAt.remove(id);
        storedSeconds.remove(id);
    }
}
