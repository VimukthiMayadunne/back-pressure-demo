package dev.shared.resources;

/** The three numbers that control the demo. */
record DemoConfig(int totalItems, long consumerDelayMillis, int bufferSize) {

    /** 20 items, a consumer that needs 300 ms per item, and room for 4 items between producer and consumer. */
    static DemoConfig defaults() {
        return new DemoConfig(20, 300, 4);
    }
}
