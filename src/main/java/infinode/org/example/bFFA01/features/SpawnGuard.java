package infinode.org.example.bFFA01.features;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Brief invulnerability after join, respawn, or map arrival. */
public final class SpawnGuard {

    private final ConcurrentHashMap<UUID, Long> until = new ConcurrentHashMap<>();

    public void arm(UUID id, long nowMillis, int seconds) {
        if (id == null || seconds <= 0) {
            return;
        }
        until.put(id, nowMillis + seconds * 1_000L);
    }

    public boolean isProtected(UUID id, long nowMillis) {
        if (id == null) {
            return false;
        }
        Long end = until.get(id);
        if (end == null) {
            return false;
        }
        if (nowMillis >= end) {
            until.remove(id, end);
            return false;
        }
        return true;
    }

    public void clear(UUID id) {
        if (id != null) {
            until.remove(id);
        }
    }
}
