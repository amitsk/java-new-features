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
