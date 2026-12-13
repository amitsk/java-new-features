package com.example;

import com.example.generics.Box;
import com.example.records.Point;
import com.example.sealed.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.management.ManagementFactory;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.*;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.*;

/** Executable solutions. Run one with ./gradlew :app:test --tests 'com.example.ChapterTest.chapter01' */
class ChapterTest {
    @Test void chapter01() {
        assertEquals(25, Runtime.version().feature());
        assertEquals("25", System.getProperty("java.specification.version"));
    }

    @Test void chapter02() throws IOException {
        // Gradle copies src/main/resources onto the runtime classpath.
        try (var config = App.class.getResourceAsStream("/logback.xml")) {
            assertNotNull(config);
            assertTrue(config.read() != -1);
        }
    }

    @Test @Tag("fast") void chapter03() {
        var calculator = new Calculator();
        assertEquals(2.5, calculator.divide(5, 2));
        assertThrows(ArithmeticException.class, () -> calculator.divide(5, 0));
    }

    @Test void chapter04() {
        Box<String> word = new Box<>("Java");
        Box<Integer> length = word.map(String::length);
        assertEquals(4, length.getValue());
        assertEquals("Java", word.getValue());
    }

    @Test @Tag("streams") void chapter05() {
        var names = List.of("Zoe", "Alex", "Anna", "Alex");
        var result = names.stream().filter(name -> name.length() >= 4)
                .distinct().sorted().toList();
        assertEquals(List.of("Alex", "Anna"), result);
    }

    @Test void chapter06() {
        var point = new Point(3, 4);
        assertEquals(new Point(3, 4), point);
        assertEquals(5.0, point.distanceTo(Point.origin()));
        assertEquals(5_000_000.0, new Point(3_000_000, 4_000_000).distanceTo(Point.origin()));
    }

    @Test void chapter07() {
        List<Shape> shapes = List.of(new Circle(1), new Rectangle(2, 3), new Triangle(2, 3));
        var labels = shapes.stream().map(shape -> switch (shape) {
            case Circle c -> "round";
            case Rectangle r -> "four sides";
            case Triangle t -> "three sides";
        }).toList();
        assertEquals(List.of("round", "four sides", "three sides"), labels);
    }

    @Test void chapter08() {
        var inputs = List.of(2, 3, 4);
        assertEquals(List.of(2, 5, 9), inputs.stream()
                .gather(Gatherers.scan(() -> 0, Integer::sum)).toList());
        assertEquals(List.of(9), inputs.stream()
                .gather(Gatherers.fold(() -> 0, Integer::sum)).toList());
    }

    @Test void chapter09() {
        var primary = assertThrows(IOException.class, () -> {
            try (AutoCloseable resource = () -> { throw new IOException("close"); }) {
                throw new IOException("read");
            }
        });
        assertEquals("read", primary.getMessage());
        assertEquals(1, primary.getSuppressed().length);
        assertEquals("close", primary.getSuppressed()[0].getMessage());
    }

    @Test void chapter10() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var mapper = new ObjectMapper();
        server.createContext("/user", exchange -> {
            try (exchange) {
                byte[] json = mapper.writeValueAsBytes(new User(1, "Ada"));
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, json.length);
                exchange.getResponseBody().write(json);
            }
        });
        server.start();
        try (var client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build()) {
            var uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/user");
            var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            assertEquals(200, response.statusCode());
            assertEquals(new User(1, "Ada"), mapper.readValue(response.body(), User.class));
        } finally {
            server.stop(0);
        }
    }

    @Test void chapter11() {
        var heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        assertTrue(heap.getUsed() >= 0);
        assertTrue(heap.getUsed() <= heap.getCommitted());
        assertTrue(heap.getMax() == -1 || heap.getCommitted() <= heap.getMax());
    }

    @Test void chapter12() throws IOException {
        var encoder = new net.logstash.logback.encoder.LogstashEncoder();
        encoder.setContext(new ch.qos.logback.classic.LoggerContext());
        encoder.start();
        try (var ignored = MDC.putCloseable("labId", "request-42")) {
            var event = new ch.qos.logback.classic.spi.LoggingEvent();
            event.setInstant(java.time.Instant.now());
            event.setLoggerName("chapter12");
            event.setMessage("Received");
            event.setLevel(ch.qos.logback.classic.Level.INFO);
            event.setMDCPropertyMap(MDC.getCopyOfContextMap());
            var json = new ObjectMapper().readTree(encoder.encode(event));
            assertEquals("request-42", json.path("labId").asText());
            assertEquals("Received", json.path("message").asText());
        } finally {
            encoder.stop();
        }
        assertNull(MDC.get("labId"));
    }

    @Test void chapter13() {
        // A Java 17 indexing idiom and its Java 21+ equivalent.
        var values = List.of("first", "last");
        assertEquals(values.get(values.size() - 1), values.getLast());
        assertThrows(IndexOutOfBoundsException.class, () -> List.of().get(-1));
        assertThrows(java.util.NoSuchElementException.class, () -> List.of().getLast());
    }

    @Test void chapter14() {
        java.lang.foreign.MemorySegment segment;
        try (var arena = Arena.ofConfined()) {
            segment = arena.allocate(JAVA_INT, 2);
            segment.setAtIndex(JAVA_INT, 1, 42);
            assertEquals(42, segment.get(JAVA_INT, JAVA_INT.byteSize()));
            assertThrows(IndexOutOfBoundsException.class, () -> segment.getAtIndex(JAVA_INT, 2));
        }
        assertThrows(IllegalStateException.class, () -> segment.getAtIndex(JAVA_INT, 0));
    }

    private static final ScopedValue<String> REQUEST = ScopedValue.newInstance();

    @Test void chapter15() {
        ScopedValue.where(REQUEST, "outer").run(() -> {
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var id = REQUEST.get();
                var result = executor.submit(() -> {
                    assertTrue(Thread.currentThread().isVirtual());
                    assertFalse(REQUEST.isBound());
                    return ScopedValue.where(REQUEST, id).call(REQUEST::get);
                });
                assertEquals(id, assertDoesNotThrow(() -> result.get(5, TimeUnit.SECONDS)));
            }
        });
        assertFalse(REQUEST.isBound());
    }
}
