package dev.shared.resources;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/** Part 1: a plain queue between two threads. Nothing ever tells the producer to wait. */
final class WithoutBackPressure {

    private final DemoConfig config;

    WithoutBackPressure(DemoConfig config) {
        this.config = config;
    }

    /** Runs the scenario and returns the most items that were ever waiting at once. */
    int run() throws InterruptedException {
        EventTracker tracker = new EventTracker();
        BlockingQueue<Integer> queue = new LinkedBlockingQueue<>();   // unbounded: add() never blocks

        Thread producer = new Thread(() -> produce(queue, tracker));
        Thread consumer = new Thread(() -> consume(queue, tracker));

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();

        return tracker.peak();
    }

    @SuppressWarnings("JavaPrintToLogpoint") // console output is the demo
    private void produce(BlockingQueue<Integer> queue, EventTracker tracker) {
        for (int item = 1; item <= config.totalItems(); item++) {
            queue.add(item);                                          // the producer is never asked to wait
            tracker.produced("pushed #" + item);
        }
        System.out.println("          ^ producer is already DONE. Nothing ever slowed it down.");
    }

    @SuppressWarnings("BusyWait") // the sleep simulates slow work, it does not poll
    private void consume(BlockingQueue<Integer> queue, EventTracker tracker) {
        try {
            for (int count = 0; count < config.totalItems(); count++) {
                int item = queue.take();
                Thread.sleep(config.consumerDelayMillis());           // slow work
                tracker.consumed("finished #" + item);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
