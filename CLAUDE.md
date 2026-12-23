# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A small demo that runs one fast-producer / slow-consumer scenario twice and prints the peak number of items waiting at once: first with a plain unbounded queue, then with a Pekko Streams pipeline that applies back-pressure. Java 21, Maven, single dependency (`pekko-stream_2.13` 2.0.0, the Apache fork of Akka; imports are `org.apache.pekko.*`). No tests (`src/test/java` is empty, no test dependency in the pom).

## Commands

Run the demo (takes about 12 s, because both parts sleep 300 ms x 20 items):

```
mvn -q compile exec:java
```

The pom pins `maven-compiler-plugin` 3.13.0 (Maven 3.8's default 3.1 ignores `maven.compiler.release` and compiles at source level 5) and sets the exec plugin's `mainClass` to `dev.shared.resources.Main`. Keep both, or `mvn compile` and `exec:java` break.

IntelliJ also works (`.idea/` is present): run `Main` directly.

Maven here resolves through a private artifact registry, so `-o` (offline) fails unless the plugins are already cached.

## Architecture

`Main` builds one `DemoConfig` and runs the two scenarios in sequence. Each scenario is a class with `int run()` that returns the peak "waiting" count, which `Main` prints as the comparison.

- `DemoConfig` is a record of the three knobs: `totalItems` (20), `consumerDelayMillis` (300), `bufferSize` (4). Change the demo here.
- `EventTracker` is shared by both scenarios and is what makes the numbers comparable. `produced()` increments an atomic "waiting" counter and updates the peak, `consumed()` decrements it, and each call prints a log line with a `#` bar. Create a fresh instance per run, because it takes its start time at construction.
- `WithoutBackPressure` runs producer and consumer on two raw threads connected by an unbounded `LinkedBlockingQueue`. The producer finishes immediately, so the peak equals `totalItems`.
- `WithBackPressure` builds a Pekko stream: `Source.range(...).map(tracker.produced).async().toMat(Sink.foreach(sleep + tracker.consumed))`. `.async()` splits it into two actors so they run concurrently, and `Attributes.inputBuffer(bufferSize, bufferSize)` keeps the buffer tiny. Downstream demand throttles the source, so the peak stays near `bufferSize` (observed 5 with the defaults, i.e. buffer plus the item in flight). It creates its own `ActorSystem` and terminates it in `finally`.

When adding a scenario or changing a part, keep the "waiting" metric defined only in `EventTracker`, so the result stays comparable across parts.
