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
 * Part 2: the same producer and consumer, connected by a Pekko stream.
 * The consumer's demand travels upstream, so the producer only emits when there is room.
 */
final class WithBackPressure {

    private final DemoConfig config;

    WithBackPressure(DemoConfig config) {
        this.config = config;
    }

    /** Runs the scenario and returns the most items that were ever waiting at once. */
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
        return fastProducer(tracker)
                .async()                                              // producer and consumer run independently
                .toMat(slowConsumer(tracker), Keep.right())
                .withAttributes(Attributes.inputBuffer(config.bufferSize(), config.bufferSize()));  // tiny buffer
    }

    /** Could emit every item instantly. It only emits when the stream asks for one. */
    private Source<Integer, NotUsed> fastProducer(EventTracker tracker) {
        return Source.range(1, config.totalItems())
                .map(item -> {
                    tracker.produced("emitted #" + item);
                    return item;
                });
    }

    private Sink<Integer, CompletionStage<Done>> slowConsumer(EventTracker tracker) {
        return Sink.foreach(item -> {
            Thread.sleep(config.consumerDelayMillis());               // slow work
            tracker.consumed("finished #" + item);
        });
    }
}
