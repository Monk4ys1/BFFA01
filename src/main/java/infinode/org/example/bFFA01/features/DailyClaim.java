package infinode.org.example.bFFA01.features;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** One claim per UTC calendar day, kept in memory (and optionally mirrored to meta.yml). */
public final class DailyClaim {

    private final ConcurrentHashMap<UUID, Long> lastDay = new ConcurrentHashMap<>();

    public static long todayUtc(long nowMillis) {
        return LocalDate.ofInstant(Instant.ofEpochMilli(nowMillis), ZoneOffset.UTC).toEpochDay();
    }

    public static boolean canClaim(long lastEpochDay, long todayEpochDay) {
        return lastEpochDay != todayEpochDay;
    }

    public void remember(UUID id, long epochDay) {
        if (id != null) {
            lastDay.put(id, epochDay);
        }
    }

    public long remembered(UUID id) {
        if (id == null) {
            return Long.MIN_VALUE;
        }
        return lastDay.getOrDefault(id, Long.MIN_VALUE);
    }

    /** @return true when the claim is granted and recorded */
    public boolean tryClaim(UUID id, long nowMillis) {
        if (id == null) {
            return false;
        }
        long today = todayUtc(nowMillis);
        while (true) {
            Long previous = lastDay.get(id);
            long last = previous == null ? Long.MIN_VALUE : previous;
            if (!canClaim(last, today)) {
                return false;
            }
            if (previous == null) {
                if (lastDay.putIfAbsent(id, today) == null) {
                    return true;
                }
            } else if (lastDay.replace(id, previous, today)) {
                return true;
            }
        }
    }

    public void clear(UUID id) {
        if (id != null) {
            lastDay.remove(id);
        }
    }
}
