package dev.shared.resources;

/** Runs the same fast-chef / slow-waiter problem twice and compares the results. */
public final class Main {

    private Main() {
    }

    @SuppressWarnings("JavaPrintToLogpoint") // console output is the demo
    public static void main(String[] args) throws Exception {
        DemoConfig config = DemoConfig.defaults();

        System.out.println("=== ROUND 1: WITHOUT back-pressure (the chef never waits) ===");
        int withoutPeak = new WithoutBackPressure(config).run();

        System.out.println();
        System.out.println("=== ROUND 2: WITH back-pressure (Pekko Streams) ===");
        int withPeak = new WithBackPressure(config).run();

        System.out.println();
        System.out.println("=== SCORE: most plates waiting at the same time ===");
        System.out.printf("Without back-pressure: %2d%n", withoutPeak);
        System.out.printf("With back-pressure:    %2d%n", withPeak);
    }
}
