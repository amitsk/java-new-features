# Chapter 14: Foreign Function & Memory API

**[← Chapter 13: Migration](13-migration.md)** | **[Chapter 15: Modern concurrency →](15-concurrency.md)**

## Who owns the bytes?

Java arrays work well for most data. Sometimes a C library expects a pointer to native memory. The Foreign Function & Memory API became final in Java 22 (JEP 454). It lets Java describe that memory and call native functions.

- An `Arena` controls allocation lifetime. A confined arena also restricts access to its owner thread.
- A `MemorySegment` represents a bounded region. A slice shares its storage and lifetime.
- A `ValueLayout` specifies the size, alignment and byte order of a value.

```java
import java.lang.foreign.*;

try (var arena = Arena.ofConfined()) {
    var layout = ValueLayout.JAVA_INT;
    var pair = arena.allocate(layout, 2);
    pair.setAtIndex(layout, 1, 42);
    IO.println(pair.get(layout, layout.byteSize()));  // 42
}
```

The second integer starts four bytes from the beginning. `getAtIndex` counts elements while `get` counts bytes. Closing the arena invalidates both the segment and any slices. Use a shared arena when several threads need access, coordinate writes and wait for readers before closing.

## Call a C function

Run [NativeLength.java](../examples/NativeLength.java) on a platform whose default native lookup exposes C’s `strlen`.

```bash
java --enable-native-access=ALL-UNNAMED examples/NativeLength.java
```

The output is **5**. The string `café` contains four Unicode code points. Its UTF-8 representation takes five bytes, followed by a zero byte added by `allocateFrom`. C’s `strlen` stops at that terminator.

1. `Linker.nativeLinker()` selects the platform calling convention. The lookup resolves the function address.
2. The descriptor specifies the return type first, then the pointer argument. Using the canonical `size_t` layout accounts for platform differences.
3. The downcall handle invokes native code while the arena is open. The returned count remains usable after the arena closes.

The native access flag grants permission to all classpath code in this invocation. Use trusted libraries and check descriptors against their C declarations. A wrong signature or invalid pointer can crash the JVM. The chapter test uses only memory operations and needs no special flag.

## Exercise

Store 42 in the second of two native integers. Try reading the third element and then accessing the closed segment.

```bash
./gradlew :app:test --tests com.example.ChapterTest.chapter14
```

<details>
<summary>Solution</summary>

Use index 1 or byte offset 4. Index 2 throws IndexOutOfBoundsException. Access after arena closure throws IllegalStateException.

[Read the executable solution](../app/src/test/java/com/example/ChapterTest.java#L155)

</details>


## Key takeaways

Keep ownership visible, check units and match the native ABI. See the [Arena API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/foreign/Arena.html) and [Linker API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/foreign/Linker.html).

---

**[← Chapter 13: Migration](13-migration.md)** | **[Chapter 15: Modern concurrency →](15-concurrency.md)**
