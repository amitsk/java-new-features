# Chapter 13: Migrating from Java 17 or 21 to Java 25

**[← Chapter 12: Logging](12-logging.md)** | **[Chapter 14: Foreign functions and memory →](14-foreign-memory.md)**

## Establish a baseline

Suppose a service reads the last item in a list and returns a specific error when the list is empty. Upgrading the JVM and rewriting the list code at the same time makes it harder to identify why the error changed. Start by recording test results, startup time and a representative request on your existing JDK.

| Starting point | Check before upgrading |
|---|---|
| Java 17 | Look for implicit default charset assumptions. Java 18 standardized UTF-8 as the default for most APIs. Test non-ASCII files and specify the intended charset. |
| Java 21 | Find preview flags and APIs. Revisit structured concurrency and scoped values against the Java 25 signatures. Recompile preview code with the matching JDK. |
| Both | Check build plugins, annotation processors, bytecode libraries, monitoring agents and startup flags. Check for dependencies on the Security Manager, permanently disabled in JDK 24. |

## Separate runtime and source changes

1. Update your wrapper and plugins to versions supporting the target JDK. This project uses Gradle 9.4.1. Check the JVM reported by `./gradlew --version`.
2. Run the existing application artifact on JDK 25. Watch for startup errors, warnings about native access and failures in reflective code.
3. Rebuild on JDK 25. If you still ship to older runtimes, set `options.release = 17` or `21` on Java compile tasks for the compatible modules and test on that runtime. This tutorial uses APIs that require 25.
4. Compare behavior and performance with the baseline. Roll out gradually and retain the previous artifact and JVM configuration until you have verified the upgrade.

## Inspect a real artifact

From the repository root on macOS or Linux, use the distribution task to collect the application and its runtime libraries. The application JAR alone omits dependencies.

```bash
./gradlew :app:installDist test
lib=app/build/install/app/lib
jdeps --multi-release 25 --jdk-internals --class-path "$lib/*" "$lib/app.jar"
jdeprscan --release 25 --class-path "$lib/*" "$lib/app.jar"
```

The first command-line tool reports dependencies on internal JDK APIs. The second finds uses of deprecated Java SE APIs. Investigate missing-class errors before interpreting the results. Static analysis can miss reflective calls, so exercise real startup paths too.

In this project, `jdeps` reports `sun.misc.Unsafe` in the Disruptor classes bundled with Logstash Encoder 8.1. The output identifies the dependency JAR. A static reference alone does not establish that the console logger executes that code. Track upstream changes and repeat the scan when upgrading the encoder.

## Exercise

Replace an indexed last-element lookup with getLast. Check populated and empty lists.

```bash
./gradlew :app:test --tests com.example.ChapterTest.chapter13
```

<details>
<summary>Solution</summary>

Both return the last item for a populated list. On an empty list the indexed lookup throws IndexOutOfBoundsException while getLast throws NoSuchElementException.

[Read the executable solution](../app/src/test/java/com/example/ChapterTest.java#L147)

</details>


## Key takeaways

Change one variable at a time. A passing compile checks API availability. Tests check contracts, including exception types. See the [JDK 25 migration guide](https://docs.oracle.com/en/java/javase/25/migrate/).

---

**[← Chapter 12: Logging](12-logging.md)** | **[Chapter 14: Foreign functions and memory →](14-foreign-memory.md)**
