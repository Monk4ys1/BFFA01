package infinode.org.example.bFFA01.features;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks last activity for optional AFK kicks. */
public final class AfkWatch {

    private final ConcurrentHashMap<UUID, Long> lastTouch = new ConcurrentHashMap<>();

    public void touch(UUID id, long nowMillis) {
        if (id != null) {
            lastTouch.put(id, nowMillis);
        }
    }

    public boolean isAfk(UUID id, long nowMillis, int limitSeconds) {
        if (id == null || limitSeconds <= 0) {
            return false;
        }
        Long last = lastTouch.get(id);
        if (last == null) {
            return false;
        }
        return nowMillis - last >= limitSeconds * 1_000L;
    }

    public void clear(UUID id) {
        if (id != null) {
            lastTouch.remove(id);
        }
    }
}
