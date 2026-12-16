package infinode.org.example.bFFA01.features;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Counts kills inside a short window for double / triple announcements. */
public final class MultiKillTracker {

    private record Entry(int count, long lastMillis) {
    }

    private final ConcurrentHashMap<UUID, Entry> entries = new ConcurrentHashMap<>();

    public int note(UUID id, long nowMillis, long windowMillis) {
        if (id == null) {
            return 1;
        }
        if (windowMillis <= 0L) {
            entries.put(id, new Entry(1, nowMillis));
            return 1;
        }
        while (true) {
            Entry previous = entries.get(id);
            int next = 1;
            if (previous != null && nowMillis - previous.lastMillis() <= windowMillis) {
                next = previous.count() + 1;
            }
            Entry updated = new Entry(next, nowMillis);
            if (previous == null) {
                if (entries.putIfAbsent(id, updated) == null) {
                    return next;
                }
            } else if (entries.replace(id, previous, updated)) {
                return next;
            }
        }
    }

    public void clear(UUID id) {
        if (id != null) {
            entries.remove(id);
        }
    }

    public static String label(int count) {
        return switch (count) {
            case 2 -> "DOUBLE";
            case 3 -> "TRIPLE";
            case 4 -> "QUADRA";
            case 5 -> "PENTA";
            default -> count >= 6 ? "MULTI" : "";
        };
    }

    public static String messageKey(int count) {
        String label = label(count);
        return label.isEmpty() ? "" : "multi-kill-" + label.toLowerCase(Locale.ROOT);
    }
}
