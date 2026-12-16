package infinode.org.example.bFFA01.features;

/** Accumulates camp time above spawn + offset without combat. */
public final class AntiCampClock {

    public record Progress(long elapsedMillis, boolean punish) {
    }

    private AntiCampClock() {
    }

    public static Progress progress(boolean camping, long previousElapsedMillis, long deltaMillis, int thresholdSeconds) {
        if (!camping || thresholdSeconds <= 0) {
            return new Progress(0L, false);
        }
        long elapsed = Math.max(0L, previousElapsedMillis) + Math.max(0L, deltaMillis);
        long threshold = thresholdSeconds * 1_000L;
        if (elapsed >= threshold) {
            return new Progress(0L, true);
        }
        return new Progress(elapsed, false);
    }

    public static boolean isCamping(double playerY, double spawnY, int yOffset) {
        return playerY >= spawnY + Math.max(0, yOffset);
    }
}
