package dev.shared.resources;

/** Runs the same fast-producer / slow-consumer problem twice and compares the results. */
public final class Main {

    private Main() {
    }

    @SuppressWarnings("JavaPrintToLogpoint") // console output is the demo
    public static void main(String[] args) throws Exception {
        DemoConfig config = DemoConfig.defaults();

        System.out.println("=== PART 1: WITHOUT back-pressure (plain queue, producer never waits) ===");
        int withoutPeak = new WithoutBackPressure(config).run();

        System.out.println();
        System.out.println("=== PART 2: WITH back-pressure (Pekko Streams) ===");
        int withPeak = new WithBackPressure(config).run();

        System.out.println();
        System.out.println("=== RESULT: most items waiting at the same time ===");
        System.out.printf("Without back-pressure: %2d%n", withoutPeak);
        System.out.printf("With back-pressure:    %2d%n", withPeak);
    }
}
