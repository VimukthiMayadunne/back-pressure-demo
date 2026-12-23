package dev.shared.resources;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Round 1: the chef (the producer) puts plates on a counter with no size limit.
 * Nobody ever tells him to wait for the waiter (the consumer).
 */
final class WithoutBackPressure {

    private final DemoConfig config;

    WithoutBackPressure(DemoConfig config) {
        this.config = config;
    }

    /** Runs the scenario and returns the most plates that were ever waiting at once. */
    int run() throws InterruptedException {
        EventTracker tracker = new EventTracker();
        BlockingQueue<Integer> counter = new LinkedBlockingQueue<>();   // no size limit: add() never blocks

        Thread chef = new Thread(() -> chefCooks(counter, tracker));
        Thread waiter = new Thread(() -> waiterServes(counter, tracker));

        chef.start();
        waiter.start();
        chef.join();
        waiter.join();

        return tracker.peak();
    }

    @SuppressWarnings("JavaPrintToLogpoint") // console output is the demo
    private void chefCooks(BlockingQueue<Integer> counter, EventTracker tracker) {
        for (int plate = 1; plate <= config.totalPlates(); plate++) {
            counter.add(plate);                                         // the chef is never asked to wait
            tracker.cooked("cooked plate #" + plate);
        }
        System.out.println("          ^ the chef is already DONE. Nobody ever told him to slow down.");
    }

    @SuppressWarnings("BusyWait") // the sleep simulates a slow waiter, it does not poll
    private void waiterServes(BlockingQueue<Integer> counter, EventTracker tracker) {
        try {
            for (int count = 0; count < config.totalPlates(); count++) {
                int plate = counter.take();
                Thread.sleep(config.waiterDelayMillis());               // slow work
                tracker.served("served plate #" + plate);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
