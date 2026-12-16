package infinode.org.example.bFFA01.features;

import infinode.org.example.bFFA01.util.KeyedCooldown;

import java.util.UUID;

/** Ender pearl cooldown. Window 0 disables the gate. */
public final class PearlGate {

    private volatile KeyedCooldown cooldown;
    private volatile long windowMillis;

    public PearlGate(int seconds) {
        resize(seconds);
    }

    public void resize(int seconds) {
        long millis = Math.max(0, seconds) * 1_000L;
        this.windowMillis = millis;
        this.cooldown = millis <= 0L ? null : new KeyedCooldown(millis);
    }

    public long windowMillis() {
        return windowMillis;
    }

    /**
     * @return remaining millis when blocked, otherwise 0 and the throw is recorded
     */
    public long tryThrow(UUID id, long nowMillis) {
        KeyedCooldown gate = cooldown;
        if (gate == null || id == null) {
            return 0L;
        }
        long remaining = gate.remainingMillis(id, nowMillis);
        if (remaining > 0L) {
            return remaining;
        }
        gate.markUsed(id, nowMillis);
        return 0L;
    }

    public long remaining(UUID id, long nowMillis) {
        KeyedCooldown gate = cooldown;
        if (gate == null || id == null) {
            return 0L;
        }
        return gate.remainingMillis(id, nowMillis);
    }
}
