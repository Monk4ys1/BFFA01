package infinode.org.example.bFFA01.features;

/** Global movement freeze right after a map swap. */
public final class MapFreeze {

    private volatile long untilMillis;

    public void arm(long nowMillis, int seconds) {
        if (seconds <= 0) {
            untilMillis = 0L;
            return;
        }
        untilMillis = nowMillis + seconds * 1_000L;
    }

    public boolean active(long nowMillis) {
        long until = untilMillis;
        if (until <= 0L) {
            return false;
        }
        if (nowMillis >= until) {
            untilMillis = 0L;
            return false;
        }
        return true;
    }

    public void clear() {
        untilMillis = 0L;
    }
}
