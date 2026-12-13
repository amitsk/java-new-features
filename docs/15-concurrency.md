# Chapter 15: Modern concurrency

**[← Chapter 14: Foreign functions and memory](14-foreign-memory.md)** | **[Contents](../README.md)**

## Choose the unit of work

Imagine a request that fetches a customer and recent orders. Both operations spend most of their time waiting for I/O. Starting one virtual thread per operation lets them overlap. For CPU-heavy work such as compression, use bounded parallelism based on available processors.

| Need | Java 25 tool |
|---|---|
| Run blocking work concurrently | Virtual threads, final since Java 21 |
| Limit access to ten database connections | A connection pool or a semaphore with ten permits |
| Pass a request ID down a call stack | Scoped values, final in Java 25 |
| Give related subtasks one failure policy | Structured concurrency, fifth preview in Java 25 |

## Retrieve results and observe failures

Try this inside a method that declares `throws Exception`. Both tasks start before either result is requested.

```java
try (var executor = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
    var customer = executor.submit(() -> "Ada");
    var orders = executor.submit(() -> 3);
    IO.println(customer.get() + " placed " + orders.get() + " orders");
}
```

A failed task reports its cause through `ExecutionException` when you call `get()`. Waiting on one future can delay discovering a failure in another. Closing the executor waits for submitted tasks to finish. A timed `get` limits the caller’s wait, so also configure network timeouts and cancel unfinished work when appropriate. Cancellation by interruption requires cooperative tasks.

## Keep request context local

```java
static final ScopedValue<String> REQUEST = ScopedValue.newInstance();

void handle() {
    ScopedValue.where(REQUEST, "req-17").run(() -> IO.println(REQUEST.get()));
}
```

The binding ends when the callback returns or throws. Calling `get()` without a binding throws `NoSuchElementException`. A normal executor submission starts without the caller’s binding. Capture the ID in the caller and bind it inside the task, as shown in the exercise. Prefer immutable context objects.

## Compare the preview API

Run [Preview.java](../examples/Preview.java) using `java --enable-preview --source 25 examples/Preview.java`. The default structured scope cancels unfinished siblings on failure and waits for threads to exit when closed. Subtasks inherit scoped bindings captured when the scope opens. Try replacing one task body with a thrown exception and observe where the failure surfaces.

## Exercise

Pass a scoped request ID to a virtual thread submitted to an executor. Verify the binding ends afterward.

```bash
./gradlew :app:test --tests com.example.ChapterTest.chapter15
```

<details>
<summary>Solution</summary>

Capture the ID before submission, verify the worker starts unbound and rebind with ScopedValue.where inside the task. Check the returned value and verify the caller is unbound after scope exit.

[Read the executable solution](../app/src/test/java/com/example/ChapterTest.java#L168)

</details>


## Key takeaways

Virtual threads simplify blocking code. Limit scarce resources separately, give I/O a deadline and decide how related tasks should fail together. See [ScopedValue](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ScopedValue.html) and [StructuredTaskScope](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/StructuredTaskScope.html).

---

**[← Chapter 14: Foreign functions and memory](14-foreign-memory.md)** | **[Contents](../README.md)**
