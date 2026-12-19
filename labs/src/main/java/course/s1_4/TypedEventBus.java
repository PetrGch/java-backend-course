package course.s1_4;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A type-safe heterogeneous container: one map holds handlers for many event
 * types. The Class<T> object is a "type token" that carries T at runtime,
 * which erasure would otherwise remove.
 */
public class TypedEventBus {

    private final Map<Class<?>, List<Consumer<?>>> handlers = new HashMap<>();

    /** Consumer<? super T>: a handler for a supertype (e.g. Object) may also listen. */
    public <T> void subscribe(Class<T> type, Consumer<? super T> handler) {
        handlers.computeIfAbsent(type, k -> new ArrayList<>()).add(handler);
    }

    /** Delivers to handlers registered for the event's exact class. Returns how many ran. */
    public <T> int publish(Class<T> type, T event) {
        List<Consumer<?>> list = handlers.getOrDefault(type, List.of());
        for (Consumer<?> raw : list) {
            @SuppressWarnings("unchecked")   // safe: subscribe() only stores Consumer<? super T> under Class<T>
            Consumer<? super T> handler = (Consumer<? super T>) raw;
            handler.accept(type.cast(event));   // checked cast at runtime via the token
        }
        return list.size();
    }
}
