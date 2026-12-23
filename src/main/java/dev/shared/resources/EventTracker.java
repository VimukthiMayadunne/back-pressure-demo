package dev.shared.resources;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Records what happens during a run. Counts the items that were produced but are not
 * finished yet, remembers the highest count, and prints one log line per event.
 */
final class EventTracker {

    private final AtomicInteger waiting = new AtomicInteger();
    private final AtomicInteger peak = new AtomicInteger();
    private final long startNanos = System.nanoTime();

    void produced(String message) {
        int now = waiting.incrementAndGet();
        peak.accumulateAndGet(now, Math::max);
        print("PRODUCER", message, now);
    }

    void consumed(String message) {
        print("CONSUMER", message, waiting.decrementAndGet());
    }

    /** The most items that were ever waiting at the same moment. */
    int peak() {
        return peak.get();
    }

    private void print(String who, String message, int waitingNow) {
        double seconds = (System.nanoTime() - startNanos) / 1e9;
        System.out.printf("[%5.2fs] %-8s %-14s waiting: %2d  %s%n",
                seconds, who, message, waitingNow, "#".repeat(waitingNow));
    }
}
