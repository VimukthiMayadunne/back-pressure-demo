# back-pressure-demo

A small demo of back-pressure. The same fast producer and slow consumer run twice:

1. **Without back-pressure:** two threads share an unbounded queue. The producer never waits, so every item piles up.
2. **With back-pressure:** an [Apache Pekko Streams](https://pekko.apache.org/) pipeline. The consumer's demand travels upstream, so the producer only emits when there is room.

Each event is logged with a `#` bar showing how many items are waiting. At the end the demo prints the peak for each run:

```
Without back-pressure: 20
With back-pressure:     5
```

## Run

Requires Java 21 and Maven.

```
mvn compile exec:java
```

It takes about 12 seconds.

## Tweak

Change the item count, consumer delay and buffer size in `DemoConfig.java`.
