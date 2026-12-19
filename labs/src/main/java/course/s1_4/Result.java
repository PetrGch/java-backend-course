package course.s1_4;

import java.util.Objects;
import java.util.function.Function;

/**
 * Either a success value of type T or an error of type E.
 * (In 1.6 this becomes a sealed interface; for now two records implement it.)
 */
public interface Result<T, E> {

    record Ok<T, E>(T value) implements Result<T, E> {}
    record Err<T, E>(E error) implements Result<T, E> {}

    static <T, E> Result<T, E> ok(T value)  { return new Ok<>(Objects.requireNonNull(value)); }
    static <T, E> Result<T, E> err(E error) { return new Err<>(Objects.requireNonNull(error)); }

    /** PECS: the function CONSUMES a T (? super T) and PRODUCES a U (? extends U). */
    default <U> Result<U, E> map(Function<? super T, ? extends U> f) {
        if (this instanceof Ok<T, E> ok) return ok(f.apply(ok.value()));
        return err(((Err<T, E>) this).error());
    }

    default <U> Result<U, E> flatMap(Function<? super T, ? extends Result<? extends U, E>> f) {
        if (this instanceof Ok<T, E> ok) {
            Result<? extends U, E> next = f.apply(ok.value());
            if (next instanceof Ok<? extends U, E> n) return ok(n.value());
            return err(((Err<? extends U, E>) next).error());
        }
        return err(((Err<T, E>) this).error());
    }

    default T orElse(T fallback) {
        return this instanceof Ok<T, E> ok ? ok.value() : fallback;
    }

    default boolean isOk() { return this instanceof Ok; }
}
