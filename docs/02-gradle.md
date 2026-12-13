# Chapter 2: Getting Started with Gradle

**[← Chapter 1: Introduction](01-introduction.md)** | **[Chapter 3: Unit Testing →](03-unit-testing.md)**

---

## Why a Build Tool?

Imagine you have 20 Java files spread across several packages, plus a handful of third-party libraries (JARs). You could compile everything by hand:

```bash
javac -cp lib/jackson.jar:lib/guava.jar -d out src/com/example/*.java
```

That gets painful fast. A **build tool** handles:
- Compiling your code in the right order
- Downloading and managing libraries (dependencies)
- Running tests
- Packaging your application with its runtime dependencies

Gradle supports Groovy and Kotlin build scripts. This repository uses Groovy.

## Verify your environment

Install JDK 25 using [Chapter 1](01-introduction.md). From the repository root run the following commands.

```bash
java -version
javac -version
./gradlew --version
```

Check that both Java tools report 25. The wrapper downloads Gradle 9.4.1 on first use. Gradle supports running on Java 25 from [9.1.0 onward](https://docs.gradle.org/current/userguide/compatibility.html). Use `gradlew.bat` on Windows.

## Project layout

- [settings.gradle](../settings.gradle) names the project and includes the `app` subproject.
- [app/build.gradle](../app/build.gradle) selects the application entry point, toolchain and dependencies.
- `app/src/main/java` contains application classes and `app/src/test/java` contains tests.
- [gradle-wrapper.properties](../gradle/wrapper/gradle-wrapper.properties) selects the Gradle distribution.

## Reading the build script

The project uses aliases such as `libs.junit` from [libs.versions.toml](../gradle/libs.versions.toml). The examples here and in later chapters expand them to Maven coordinates for readability. Avoid adding dependencies twice.

These excerpts show how Gradle chooses a compiler and resolves libraries from Maven Central.

```groovy
plugins {
    id 'application'
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

application {
    mainClass = 'com.example.App'
}

dependencies {
    implementation 'com.fasterxml.jackson.core:jackson-databind:2.23.1'
    testImplementation 'org.junit.jupiter:junit-jupiter:6.1.3'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

tasks.named('test') {
    useJUnitPlatform()
}
```

The toolchain selects Java 25 for compilation and tests. The JVM that starts Gradle is selected separately. The launcher runs JUnit tests, so only the test runtime needs it.

## Essential Gradle Tasks

```bash
./gradlew run           # Compile and run the application
./gradlew test          # Compile and run tests
./gradlew build         # Compile, test, and build a JAR
./gradlew clean         # Delete all build output
./gradlew :app:dependencies  # Print dependency tree
./gradlew tasks         # List all available tasks
```

> 💡 **Tip — Use `--info` or `--debug` when something goes wrong**
>
> ```bash
> ./gradlew test --info
> ```
> This prints detailed logs including why a test failed to compile.

---

## Incremental Builds

Gradle tracks input/output of each task. If source files haven't changed since the last build, it skips the task:

```
> Task :app:compileJava UP-TO-DATE
> Task :app:test UP-TO-DATE
```

`UP-TO-DATE` means "nothing changed — skipping". This makes builds fast, especially in large projects.

---

## Exercise

Verify that Gradle packaged a nonempty logging configuration without opening a source directory.

```bash
./gradlew :app:test --tests com.example.ChapterTest.chapter02
```

<details>
<summary>Solution</summary>

Open `/logback.xml` with `App.class.getResourceAsStream`. Check for a non-null stream and a first byte other than -1, then close it.

[Read the executable solution](../app/src/test/java/com/example/ChapterTest.java#L33)

</details>


## Key Takeaways

- Gradle replaces manual `javac` + classpath juggling with a clean build script
- Always use `./gradlew` (the wrapper), never a globally installed Gradle
- The `java { toolchain { } }` block pins your Java version in source control
- `implementation` is for app code; `testImplementation` is for test libraries only

---

**[← Chapter 1: Introduction](01-introduction.md)** | **[Chapter 3: Unit Testing →](03-unit-testing.md)**
