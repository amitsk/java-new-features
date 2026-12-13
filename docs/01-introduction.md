# Chapter 1: Introduction

**← [Table of Contents](../README.md)** | **[Chapter 2: Getting Started with Gradle →](02-gradle.md)**

---

## Welcome

This tutorial is your guide to **modern Java** — Java 17 through Java 25. If you've written Java before (or any object-oriented language), you're in the right place.

By the end, you'll be able to:

- Write cleaner, more expressive Java using **Records**, **Sealed classes**, and **Pattern Matching**
- Build and test projects with **Gradle** and **JUnit 6**
- Work with modern Java idioms like **Streams**, **Optional**, and **Text Blocks**
- Make HTTP calls using Java's **built-in HTTP client**
- Understand how the **JVM garbage collector** works — and which collector to pick
- Set up **structured JSON logging** for production applications

---

## Who This Tutorial Is For

| ✅ Great fit | ❌ Not the focus |
|---|---|
| CS students (2nd year+) who know Java basics | Absolute beginners with no programming experience |
| Developers coming from Python, JavaScript, or Go | Deep JVM internals (GC tuning, JIT compilation) |
| Java developers stuck on Java 8 or 11 | Exhaustive Spring Boot deep dives |

**Assumed knowledge:**
- Variables, loops, conditionals, basic OOP (classes, inheritance, interfaces)
- Basic command-line usage
- You've heard of Gradle/Maven, but deep expertise isn't required

Not there yet? Start with the [official Java Tutorials](https://docs.oracle.com/javase/tutorial/) — they're excellent. Come back when you're comfortable with classes and interfaces.

---

## Tools You'll Use

| Tool | Why | Link |
|------|-----|------|
| **JDK 25** | Latest LTS Java release | [Adoptium](https://adoptium.net/) or [SDKMAN!](https://sdkman.io/) |
| **Gradle** | Build tool — manages dependencies and compilation | [gradle.org](https://gradle.org/) |
| **IntelliJ IDEA Community** | Free, best-in-class Java IDE | [Download](https://www.jetbrains.com/idea/download/) |
| **JUnit 6** | Modern unit testing framework | [junit.org](https://junit.org/) |

---

## Managing Java Versions

Working on multiple projects often means needing different Java versions. Two popular tools handle this automatically.

### Option A — mise (recommended)

[mise](https://mise.jdx.dev/) is a fast, polyglot version manager (Java, Node.js, Python, …). It reads a per-project config file and activates the right version automatically when you `cd` into a directory.

**Install mise:**
```bash
curl https://mise.run | sh
# Add to your shell (bash/zsh):
echo 'eval "$(~/.local/bin/mise activate bash)"' >> ~/.bashrc
source ~/.bashrc
```

**Install and use Java 25:**
```bash
mise use --global java@corretto-25   # Amazon Corretto 25 — sets global default
java -version                        # openjdk version "25" ...
```

**Pin the Java version per project** by creating a `.mise.toml` file in the project root:

```toml
# .mise.toml  — checked into git, shared with the whole team
[tools]
java = "corretto-25"
```

Run `mise install` in the project and use `mise exec -- java -version` to verify the selected JDK.

> 💡 Available Java distributions via mise: `corretto-25`, `temurin-25`, `zulu-25`, `graalvm-25`. Run `mise ls-remote java` to see all options.

**Other useful mise commands:**
```bash
mise install              # install all tools declared in .mise.toml
mise list                 # show installed versions
mise use java@temurin-25  # switch to Temurin 25 for this project only
mise exec -- java -version # run a command with the project's Java version
```

> 📝 **Note — `.tool-versions` for asdf compatibility**
>
> mise also supports the legacy `.tool-versions` format used by [asdf](https://asdf-vm.com/):
> ```
> # .tool-versions
> java corretto-25
> ```
> Either file works; `.mise.toml` is preferred for new projects.

---

### Option B — SDKMAN!

[SDKMAN!](https://sdkman.io/) is the long-standing Java version manager, especially popular on macOS/Linux:

```bash
sdk list java
# Replace VERSION with a listed JDK 25 identifier.
sdk install java VERSION
sdk use java VERSION
java -version
```

With Java 25 active, run `sdk env init` to generate a project-specific `.sdkmanrc`.

Enable auto-switching: `sdkman_auto_env=true` in `~/.sdkman/etc/config`.

---

## Java's Release Cadence & LTS Versions

Understanding how Java versions work is important for choosing where to invest your learning.

### The 6-Month Cadence

Since Java 9 (2017), Oracle ships **a new Java version every 6 months** — in March and September. This is a big change from the old 2–3 year release cycle.

```
Java 17 (LTS) → 18 → 19 → 20 → Java 21 (LTS) → 22 → 23 → 24 → Java 25 (LTS) → ...
  Sep '21                           Sep '23                          Sep '25
```

The rapid cadence means smaller, more focused feature sets per release — no more waiting years for a big bang.

### Long-Term Support (LTS) Releases

Java 17, 21 and 25 are recent LTS releases. Java 25 is the latest LTS. Support periods depend on your distribution and contract. See [Oracle’s support roadmap](https://www.oracle.com/java/technologies/java-se-support-roadmap.html) for Oracle JDK.

### Preview and final features

Preview features may change or disappear. Use the matching JDK and opt in at compile time and runtime. Final features require no preview flags.

## What's New in Java 25

Java 25 is the **current LTS release (September 2025)** and the version this tutorial targets. Here are the highlights:

| Feature | JEP | Status |
|---------|-----|--------|
| Compact source files and instance main methods | JEP 512 | Final |
| Flexible constructor bodies | JEP 513 | Final |
| Module import declarations | JEP 511 | Final |
| Scoped values | JEP 506 | Final |
| Primitive types in patterns | JEP 507 | Third preview |
| Structured concurrency | JEP 505 | Fifth preview |

See the [Java 25 language changes](https://docs.oracle.com/en/java/javase/25/language/java-language-changes-summary.html) and [JDK 25 feature list](https://openjdk.org/projects/jdk/25/). Stream gatherers became final in Java 24.

We'll cover **Structured Concurrency**, **Scoped Values**, **Stream Gatherers**, and **Primitive Patterns** in [Chapter 8](08-java17-21-features.md).

When migrating from Java 21, check dependencies, removed APIs and JVM flags. Recompile and run your tests on JDK 25.

---

## How to Read This Tutorial

Each chapter:
1. Starts with **why the feature matters** — not just how it works
2. Shows the **"old way"** (pre-Java 17) then the **new way** so you appreciate the improvement
3. Includes snippets. Run selected examples from `app/src/` and `examples/`
4. Ends with **Key Takeaways**
5. Uses callouts:
   - 💡 **Tip** — best practices and efficiency hints
   - ⚠️ **Watch Out** — common mistakes that will bite beginners
   - 📝 **Note** — deeper context, good to know but not critical

---

## Exercise

Check the running JVM’s feature version without parsing a vendor-specific version string.

```bash
./gradlew :app:test --tests com.example.ChapterTest.chapter01
```

<details>
<summary>Solution</summary>

Use `Runtime.version().feature()` for the numeric release. The test also checks that the specification version is `"25"`.

[Read the executable solution](../app/src/test/java/com/example/ChapterTest.java#L28)

</details>


## Key Takeaways

- Java ships every 6 months; **LTS releases** (17, 21, 25 …) are the stable production targets
- **Java 25 (Sep 2025)** is the current LTS — this tutorial targets Java 25
- Preview features require `--enable-preview`; Final features are stable for production

---

**[Chapter 2: Getting Started with Gradle →](02-gradle.md)**
