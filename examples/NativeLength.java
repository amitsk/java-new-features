import java.lang.foreign.*;

void main() throws Throwable {
    var linker = Linker.nativeLinker();
    var strlen = linker.defaultLookup().findOrThrow("strlen");
    var size = linker.canonicalLayouts().get("size_t");
    var length = linker.downcallHandle(strlen, FunctionDescriptor.of(size, ValueLayout.ADDRESS));
    try (var arena = Arena.ofConfined()) {
        var text = arena.allocateFrom("café");
        Number bytes = (Number) length.invoke(text);
        if (bytes.longValue() != 5) throw new AssertionError(bytes);
        IO.println(bytes);
    }
}
