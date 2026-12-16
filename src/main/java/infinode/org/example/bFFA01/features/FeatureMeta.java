package infinode.org.example.bFFA01.features;

import infinode.org.example.bFFA01.managers.AtomicYamlStore;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Instance-local playtime and daily-claim day. Not shared across the MySQL cluster.
 */
public final class FeatureMeta {

    private final AtomicYamlStore store;
    private final Logger logger;

    public FeatureMeta(Path file, Logger logger) {
        this.store = AtomicYamlStore.open(file);
        this.logger = logger;
        if (store.hadLoadError() && logger != null) {
            logger.warning("feature-meta.yml could not be parsed. Daily rewards and playtime stay memory-only.");
        }
    }

    public long playtimeSeconds(UUID id) {
        if (id == null || store.hadLoadError()) {
            return 0L;
        }
        return Math.max(0L, store.configuration().getLong("playtime." + id, 0L));
    }

    public long dailyDay(UUID id) {
        if (id == null || store.hadLoadError()) {
            return Long.MIN_VALUE;
        }
        if (!store.configuration().contains("daily." + id)) {
            return Long.MIN_VALUE;
        }
        return store.configuration().getLong("daily." + id);
    }

    public void writePlaytime(UUID id, long seconds) {
        if (id == null || store.hadLoadError() || seconds < 0L) {
            return;
        }
        store.configuration().set("playtime." + id, seconds);
        saveQuietly();
    }

    public void writeDaily(UUID id, long epochDay) {
        if (id == null || store.hadLoadError()) {
            return;
        }
        store.configuration().set("daily." + id, epochDay);
        saveQuietly();
    }

    private void saveQuietly() {
        try {
            store.writeSnapshot(store.saveToString());
        } catch (IOException ex) {
            if (logger != null) {
                logger.warning("Could not save feature-meta.yml: " + ex.getMessage());
            }
        }
    }
}
