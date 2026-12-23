package dev.shared.resources;

/** The three numbers that control the demo. */
record DemoConfig(int totalPlates, long waiterDelayMillis, int counterSize) {

    /** 20 plates, a waiter who needs 300 ms per plate, and a counter with room for 4 plates. */
    static DemoConfig defaults() {
        return new DemoConfig(20, 300, 4);
    }
}
