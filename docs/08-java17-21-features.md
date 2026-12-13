# Chapter 8: Key Java 17–25 Features

**[← Chapter 7: Enums & Sealed Classes](07-enums-sealed.md)** | **[Chapter 9: Exceptions & Try-with-Resources →](09-exceptions.md)**

---

## Overview

Java releases a new version every 6 months. This chapter is a focused tour of the most impactful language and library additions from Java 17 through Java 25 (the current LTS) that aren't covered in their own dedicated chapters. The examples include earlier features for context. Preview labels refer to JDK 25.

## Compact source files and instance main methods (Java 25, JEP 512)

Run `java examples/Totals.java` from the project root. The compiler supplies an implicit class and imports public types exported by `java.base`. The launcher invokes the instance method `main`.

```java
void main() {
    var totals = Stream.of(2, 3, 4)
            .gather(Gatherers.scan(() -> 0, Integer::sum))
            .toList();
    IO.println(totals);
}
```

Each input adds to the running total, producing `[2, 5, 9]`. Try replacing `scan` with `fold` to get only the final result, `[9]`.

## Text Blocks (Java 15 — Final)

Multi-line strings drop all the escape noise:

```java
// Old way
String json = "{\n    \"name\": \"Alice\",\n    \"age\": 30\n}";

// Text block
String json = """
        {
            "name": "Alice",
            "age": 30
        }
        """;
```

The closing `"""` sets the left margin — everything to its left is stripped. Combine with `.formatted()`:

```java
String body = """
        Hello, %s! Your score is %d.
        """.formatted(name, score);
```

---

## `instanceof` Pattern Matching (Java 16 — Final)

Eliminates the redundant cast after an `instanceof` check:

```java
// Before
if (obj instanceof String) {
    String s = (String) obj;
    System.out.println(s.length());
}

// After
if (obj instanceof String s && s.length() > 5) {
    System.out.println(s.toUpperCase());
}
```

---

## Record Patterns (Java 21 — Final, JEP 440)

Pattern matching now works inside records, enabling **deconstruction** directly in `instanceof` and `switch`:

```java
record Point(int x, int y) {}
record Line(Point start, Point end) {}

// Deconstruct a record in instanceof
if (obj instanceof Point(int x, int y)) {
    System.out.println("x=" + x + ", y=" + y);
}

// Nested deconstruction in switch
String describe(Object shape) {
    return switch (shape) {
        case Circle(double r)               -> "circle r=%.1f".formatted(r);
        case Rectangle(double w, double h)  -> "rect %.1fx%.1f".formatted(w, h);
        case Line(Point(int x1, int y1),
                  Point(int x2, int y2))    -> "line (%d,%d)→(%d,%d)".formatted(x1, y1, x2, y2);
        default                             -> "unknown";
    };
}
```

> 💡 **Tip** — Record patterns combine naturally with sealed classes from Chapter 7. The compiler can verify exhaustiveness of the switch when the type is sealed.

---

## Enhanced NullPointerExceptions (Java 14 — Final)

Since Java 14, the JVM pinpoints exactly which variable was null:

```
// Before
NullPointerException at com.example.App.main(App.java:10)

// After (Java 14+)
Cannot invoke "String.length()" because "user.address" is null
```

Enabled by default since Java 14.

---

## `var` — Local Variable Type Inference (Java 10 — Final)

```java
var list = new ArrayList<String>();        // inferred: ArrayList<String>
var map  = new HashMap<String, Integer>(); // inferred: HashMap<String, Integer>

for (var entry : map.entrySet()) {
    System.out.println(entry.getKey() + " = " + entry.getValue());
}
```

Use when the type is obvious from the right-hand side. Do **not** use for fields, return types, or when the type is unclear (`var x = compute()`).

> ⚠️ **Watch Out** — `var` is compile-time type inference, not dynamic typing. Java remains statically typed.

---

## `String` Improvements (Java 11–15)

```java
"  hello  ".strip()         // "hello" — Unicode-aware trim (Java 11+)
"   ".isBlank()             // true (Java 11+)
"a\nb\nc".lines()           // Stream<String>: ["a","b","c"] (Java 11+)
"ha".repeat(3)              // "hahaha" (Java 11+)
"Value: %d".formatted(42)   // "Value: 42" — instance method of String.format (Java 15+)
```

---

## Unnamed Variables & Patterns (Java 22 — Final, JEP 456)

Use `_` when you need to receive a variable but don't care about its value:

```java
// Unnamed local variable — suppress "unused variable" warnings
try {
    int result = Integer.parseInt(s);
} catch (NumberFormatException _) {   // don't need the exception object
    System.out.println("Not a number");
}

// Unnamed pattern variable in instanceof
if (obj instanceof String _) {       // just checking the type, not binding
    count++;
}

// Unnamed pattern in switch
switch (shape) {
    case Circle _    -> System.out.println("a circle");
    case Rectangle _ -> System.out.println("a rectangle");
}

// Unnamed variable in for-each (when index is unused)
for (var _ : collection) {
    total++;
}
```

> 💡 **Tip** — `_` signals intent: "I know this value exists but I don't need it." This is cleaner than naming variables `ignored` or `unused`.

---

## Sequenced Collections (Java 21 — Final, JEP 431)

A uniform API for getting the first and last element of ordered collections:

```java
SequencedCollection<String> list = new ArrayList<>(List.of("a", "b", "c"));
list.getFirst();     // "a"
list.getLast();      // "c"
list.addFirst("z");
list.removeLast();
list.reversed();     // reversed view (no copy)

SequencedMap<String, Integer> map = new LinkedHashMap<>();
map.put("one", 1); map.put("two", 2);
map.firstEntry();    // Map.Entry<"one", 1>
map.lastEntry();     // Map.Entry<"two", 2>
map.reversed();
```

---

## Virtual Threads (Java 21 — Final, JEP 444)

Lightweight JVM-managed threads — you can create millions without exhausting memory:

```java
// Simple virtual thread
Thread.ofVirtual().start(() ->
    System.out.println("Running on virtual thread"));

// For servers: one virtual thread per task
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    IntStream.range(0, 10_000).forEach(i ->
        executor.submit(() -> handleRequest(i)));
}
```

Many blocking I/O operations inside a virtual thread cause the JVM (not the OS) to suspend it, freeing the carrier thread for other work. Great for I/O-bound high-concurrency code. Not a replacement for parallel streams when you need CPU-bound parallelism.

Since Java 24, blocking inside `synchronized` no longer pins a virtual thread to its carrier (JEP 491). Holding a lock across slow I/O can still delay other callers. Native code can still cause pinning.

## Stream Gatherers (Java 24 — Final, JEP 485)

Gatherers let you write **stateful, user-defined intermediate operations**:

```java
import java.util.stream.Gatherers;

// windowFixed — chunk stream into fixed-size windows
Stream.of(1, 2, 3, 4, 5, 6)
    .gather(Gatherers.windowFixed(2))
    .toList();
// [[1,2], [3,4], [5,6]]

// windowSliding — overlapping windows
IntStream.rangeClosed(1, 5).boxed()
    .gather(Gatherers.windowSliding(3))
    .toList();
// [[1,2,3], [2,3,4], [3,4,5]]

// scan — running accumulation (emits every step)
Stream.of(1, 2, 3, 4, 5)
    .gather(Gatherers.scan(() -> 0, Integer::sum))
    .toList();
// [1, 3, 6, 10, 15]

// mapConcurrent — parallel map with concurrency limit (great with virtual threads)
urls.stream()
    .gather(Gatherers.mapConcurrent(8, url -> fetch(url)))
    .toList();
```

Write your own gatherer with `Gatherer.ofSequential()` or `Gatherer.of()` for parallel support.

---

## Primitive Types in Patterns (Java 25 — Third Preview, JEP 507)

A primitive pattern tests whether a conversion is exact. For example, `case int i` matches a `long` only when its value fits in an `int`.

Run [Preview.java](../examples/Preview.java) with JDK 25 to try this alongside structured concurrency.

```bash
java --enable-preview --source 25 examples/Preview.java
```

For separate compilation use `javac --enable-preview --release 25 examples/Preview.java` and `java --enable-preview -cp examples Preview`.

```java
import java.util.concurrent.StructuredTaskScope;

String describe(long value) {
    return switch (value) {
        case int i -> "fits in int: " + i;
        case long l -> "needs long: " + l;
    };
}

void main() throws InterruptedException {
    try (var scope = StructuredTaskScope.open()) {
        var small = scope.fork(() -> describe(42));
        var large = scope.fork(() -> describe(3_000_000_000L));
        scope.join();
        IO.println(small.get());
        IO.println(large.get());
    }
}
```

## Flexible Constructor Bodies (Java 25 — Final, JEP 513)

Before Java 25, constructors had a strict rule: if you call `super()` or `this()`, it **must be the very first statement**. This blocked many useful patterns:

```java
// Before Java 25 — illegal!
class PositiveInt {
    final int value;
    PositiveInt(int v) {
        if (v <= 0) throw new IllegalArgumentException(); // ERROR: super() must come first
        super();
        this.value = v;
    }
}
```

Java 25 allows statements **before** the `super()` / `this()` call, under early construction rules. You can validate arguments and initialize fields declared in this class, but cannot read instance fields or call instance methods on the object being constructed:

```java
// Java 25+
class PositiveInt {
    final int value;
    PositiveInt(int v) {
        if (v <= 0) throw new IllegalArgumentException("Must be positive: " + v);
        super();  // can now come after validation
        this.value = v;
    }
}

// Useful for computing arguments passed to super()
class Circle extends Shape {
    Circle(int diameter) {
        var radius = diameter / 2.0;  // pre-process before super()
        super(radius);
    }
}
```

> 💡 **Tip** — This is especially useful for validating arguments before they reach the parent constructor.

---

## Module Import Declarations (Java 25 — Final, JEP 511)

Import an entire Java module's public API with a single statement instead of listing dozens of packages:

```java
// Before — many individual imports
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.Collectors;
import java.io.IOException;
import java.nio.file.Path;
// ...

// Java 25 — import the whole module
import module java.base;  // imports all exported packages from java.base

public class Main {
    public static void main(String[] args) throws IOException {
        List<String> lines = Files.readAllLines(Path.of("data.txt"));
        Map<Integer, List<String>> grouped = lines.stream()
            .collect(Collectors.groupingBy(String::length));
    }
}
```

> 📝 **Note** — Module imports don't make your project a JPMS module. They're just a convenience shorthand for imports. Single-type imports still take precedence over module imports if names conflict.

---

## Structured Concurrency (Java 25 — Fifth Preview, JEP 505)

In the example above, `StructuredTaskScope.open()` creates a scope whose default policy requires all subtasks to succeed. Each `fork` starts a task. If one fails, the scope requests cancellation of unfinished siblings and `join()` throws. After a successful join, read each result with `get()`. Closing the scope waits for the threads to finish, so tasks should respond to interruption.

See the [Java 25 API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/StructuredTaskScope.html) for other join policies.

## Scoped Values (Java 25 — Final, JEP 506)

Pass read-only context (request ID, user, security principal) through a deep call stack without threading it through every method signature:

```java
// Declare once (class-level constant)
private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

// Bind for the duration of a request
ScopedValue.where(REQUEST_ID, "req-abc-123").run(() -> {
    processRequest();   // and everything it calls...
});

// Anywhere down the call stack, read it
void processRequest() {
    log.info("Handling {}", REQUEST_ID.get());  // "req-abc-123"
    callDatabase();   // also gets REQUEST_ID.get() transparently
}
```

**Scoped Values vs `ThreadLocal`:**

| | `ThreadLocal` | Scoped Value |
|---|---|---|
| Binding | Can change with `set()` | Fixed within a scope, nested scopes can rebind |
| Cleanup | Call `remove()` when reusing threads | Automatic on scope exit |
| Virtual threads | Supported, consider memory per thread | Supported |
| Inheritance | Separate `InheritableThreadLocal` API | Inherited by structured subtasks, not arbitrary new threads |

A bound object can still be mutable. Prefer immutable context objects.

## Ahead-of-Time Class Loading (Java 24, JEP 483)

An AOT cache can reduce startup work by reusing class loading and linking results. Java 25 simplifies cache creation (JEP 514). For a runnable JAR named `app.jar`, use the same JDK and application for both runs.

```bash
java -XX:AOTCacheOutput=app.aot -jar app.jar

# Production run — uses the pre-built cache
java -XX:AOTCache=app.aot -jar app.jar
```

Benefits: faster startup, lower time-to-first-request — ideal for serverless and CLI tools.

> 📝 **Note** — This is different from GraalVM Native Image. AOT class loading is standard JVM, not compiled-to-native.

---

## Class-File API (Java 24 — Final, JEP 484)

A standard JDK API for reading, writing, and transforming `.class` files programmatically — replacing third-party ASM/Javassist usage:

```java
import java.lang.classfile.*;
import java.nio.file.Path;

// Read a class file
ClassFile cf = ClassFile.of();
ClassModel model = cf.parse(Path.of("MyClass.class"));

model.methods().forEach(method ->
    System.out.println(method.methodName() + " → " + method.methodTypeSymbol()));

// Transform: strip methods with the Deprecated attribute from a class
byte[] transformed = cf.transformClass(model,
    ClassTransform.dropping(element ->
        element instanceof MethodModel m &&
        m.findAttribute(Attributes.deprecated()).isPresent()));
```

Mostly relevant for framework authors, bytecode agents, and tooling. As an application developer you'll rarely use this directly, but it's good to know it exists as the standard way to do classfile manipulation.

---

## Exercise

Predict how many values scan and fold produce for 2, 3 and 4 using a sum starting at zero.

```bash
./gradlew :app:test --tests com.example.ChapterTest.chapter08
```

<details>
<summary>Solution</summary>

Scan emits each running total, giving [2, 5, 9]. Fold emits only [9].

[Read the executable solution](../app/src/test/java/com/example/ChapterTest.java#L78)

</details>


## Key Takeaways

| Feature | Java version | Impact |
|---|---|---|
| Text blocks | 15 | Cleaner multi-line strings |
| `instanceof` pattern matching | 16 | No redundant casts |
| Record patterns | 21 | Deconstruct records in switch/instanceof |
| Sequenced Collections | 21 | Uniform first/last API |
| Virtual Threads | 21 | Millions of concurrent tasks, simple blocking code |
| Unnamed variables `_` | 22 | Suppress unused variable noise |
| Stream Gatherers | 24 | User-defined windowing, folding, concurrent mapping |
| Primitive patterns | 25 preview | Pattern match on `int`, `long`, etc. |
| Flexible constructors | 25 | Pre-`super()` statements in constructors |
| Module imports | 25 | Single-line import of an entire module |
| Structured Concurrency | 25 preview | Composable, auto-cancelling concurrent tasks |
| Scoped Values | 25 | Thread-local context without the pitfalls |
| AOT Class Loading | 24 | Faster startup via pre-built class cache |

---

**[← Chapter 7: Enums & Sealed Classes](07-enums-sealed.md)** | **[Chapter 9: Exceptions & Try-with-Resources →](09-exceptions.md)**
