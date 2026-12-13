# Modern Java Features Tutorial

> A comprehensive, hands-on guide to modern Java (Java 17–25, current LTS) for CS students and beginner Java programmers.

---

## 📚 Table of Contents

| # | Chapter | Topics |
|---|---------|--------|
| 1 | [Introduction](docs/01-introduction.md) | Goals, tools, Java LTS cadence, Java 25 highlights |
| 2 | [Getting Started with Gradle](docs/02-gradle.md) | Project setup, wrapper, dependencies |
| 3 | [Unit Testing with JUnit 6](docs/03-unit-testing.md) | JUnit 6, Mockito, AssertJ, parameterized tests |
| 4 | [Generics](docs/04-generics.md) | Generic classes, methods, wildcards, PECS |
| 5 | [Collections, Streams & Functional Programming](docs/05-collections-streams.md) | Stream API, Collectors, parallel streams |
| 6 | [Records](docs/06-records.md) | Records vs POJOs, compact constructors, DTOs |
| 7 | [Enums & Sealed Classes](docs/07-enums-sealed.md) | Sealed hierarchies, exhaustive switch, pattern matching |
| 8 | [Key Java 17–25 Features](docs/08-java17-21-features.md) | Text blocks, var, virtual threads, stream gatherers, structured concurrency |
| 9 | [Try-with-Resources & Exceptions](docs/09-exceptions.md) | AutoCloseable, suppressed exceptions, custom exceptions |
| 10 | [The New HTTP Client](docs/10-http-client.md) | java.net.http, async requests, JSON |
| 11 | [Garbage Collection](docs/11-garbage-collection.md) | G1GC, ZGC, JVM flags, GC tuning basics |
| 12 | [JSON Logging with Logback](docs/12-logging.md) | Logback, Logstash encoder, MDC context |
| 13 | [Migrating from Java 17 or 21](docs/13-migration.md) | Compatibility, jdeps, jdeprscan |
| 14 | [Foreign Function & Memory API](docs/14-foreign-memory.md) | Arenas, memory segments, native calls |
| 15 | [Modern concurrency](docs/15-concurrency.md) | Virtual threads, scoped values, failure handling |

---

## 🛠️ Prerequisites

- Basic Java knowledge (variables, loops, classes, OOP)
- **JDK 25** (latest LTS) — [Adoptium](https://adoptium.net/) or see [installation options](docs/01-introduction.md)
- A code editor — [IntelliJ IDEA](https://www.jetbrains.com/idea/download/) (free) or [VS Code + Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)

Not familiar with Java basics? Start with the [official Java Tutorials](https://dev.java/learn/) first.

---

## ▶️ Running the Examples

From the repository root, try a compact source file with JDK 25. It prints `[2, 5, 9]`.

```bash
java examples/Totals.java
```

Run the application and tests in [app/src](app/src) with the Gradle wrapper. On Windows use `gradlew.bat`.

```bash
./gradlew run
./gradlew test
./gradlew :app:test --tests com.example.CalculatorTest
```

Chapters also contain partial snippets. [Chapter 8](docs/08-java17-21-features.md) includes a separate [preview example](examples/Preview.java). The Gradle build uses standard Java 25 features only.

## Practice

Each chapter has an exercise, a collapsible solution and a runnable test in [ChapterTest.java](app/src/test/java/com/example/ChapterTest.java). Try the exercise first, then compare your result. Replace `08` with any chapter number from `01` through `15`.

```bash
./gradlew :app:test --tests com.example.ChapterTest.chapter08
```

[GitHub Actions](.github/workflows/java.yml) builds and tests the project and runs the standalone examples on JDK 25. Library versions live in the [Gradle version catalog](gradle/libs.versions.toml).

[Start the tutorial →](docs/01-introduction.md)
