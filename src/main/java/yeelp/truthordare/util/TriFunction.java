package yeelp.truthordare.util;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Function;

/**
 * A three argument function that produces a result. Functions similar to {@link java.util.function.BiFunction}.
 *
 * @param <T> The type of the first argument
 * @param <U> The type of the second argument
 * @param <V> The type of the third argument
 * @param <R> The type of the output
 */
@FunctionalInterface
public interface TriFunction<T, U, V, R> {

    /**
     * Apply this function to the supplied arguments.
     *
     * @param t the first argument
     * @param u the second argument
     * @param v the third argument
     * @return the result of applying this function to the arguments.
     */
    R apply(T t, U u, V v);

    /**
     * Returns a composed function that applies a function to the result of this one/
     *
     * @param after The function to apply to the result of this function.
     * @param <W>   The type of the output.
     * @return A composed {@code TriFunction} that applies {@code after} after this.
     */
    @SuppressWarnings("unused")
    @NotNull
    default <W> TriFunction<T, U, V, W> andThen(Function<R, W> after) {
        Objects.requireNonNull(after);
        return (t, u, v) -> after.apply(this.apply(t, u, v));
    }

}
