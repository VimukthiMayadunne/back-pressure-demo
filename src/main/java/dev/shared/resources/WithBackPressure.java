package dev.shared.resources;

import org.apache.pekko.Done;
import org.apache.pekko.NotUsed;
import org.apache.pekko.actor.ActorSystem;
import org.apache.pekko.stream.Attributes;
import org.apache.pekko.stream.javadsl.Keep;
import org.apache.pekko.stream.javadsl.RunnableGraph;
import org.apache.pekko.stream.javadsl.Sink;
import org.apache.pekko.stream.javadsl.Source;

import java.util.concurrent.CompletionStage;

/**
 * Round 2: the same chef (the producer) and waiter (the consumer), connected by a Pekko stream.
 * The waiter's demand travels back to the chef, so he only cooks when there is room on the counter.
 */
final class WithBackPressure {

    private final DemoConfig config;

    WithBackPressure(DemoConfig config) {
        this.config = config;
    }

    /** Runs the scenario and returns the most plates that were ever waiting at once. */
    int run() throws Exception {
        ActorSystem system = ActorSystem.create("backpressure-demo");
        try {
            EventTracker tracker = new EventTracker();
            buildStream(tracker).run(system).toCompletableFuture().get();
            return tracker.peak();
        } finally {
            system.terminate();
            system.getWhenTerminated().toCompletableFuture().get();
        }
    }

    private RunnableGraph<CompletionStage<Done>> buildStream(EventTracker tracker) {
        return fastChef(tracker)
                .async()                                                // chef and waiter get their own workstations
                .toMat(slowWaiter(tracker), Keep.right())
                .withAttributes(Attributes.inputBuffer(config.counterSize(), config.counterSize()));  // the counter
    }

    /** Could cook every plate instantly. He only cooks when the stream asks for one. */
    private Source<Integer, NotUsed> fastChef(EventTracker tracker) {
        return Source.range(1, config.totalPlates())
                .map(plate -> {
                    tracker.cooked("cooked plate #" + plate);
                    return plate;
                });
    }

    private Sink<Integer, CompletionStage<Done>> slowWaiter(EventTracker tracker) {
        return Sink.foreach(plate -> {
            Thread.sleep(config.waiterDelayMillis());                   // slow work
            tracker.served("served plate #" + plate);
        });
    }
}
