package infinode.org.example.bFFA01.features;

import java.util.concurrent.atomic.AtomicBoolean;

/** One claim per map cycle. */
public final class FirstBlood {

    private final AtomicBoolean open = new AtomicBoolean(true);

    public void reset() {
        open.set(true);
    }

    /** @return true when this caller takes first blood */
    public boolean claim() {
        return open.compareAndSet(true, false);
    }

    public boolean available() {
        return open.get();
    }
}
