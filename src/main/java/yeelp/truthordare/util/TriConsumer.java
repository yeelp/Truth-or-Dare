package yeelp.truthordare.util;

import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * Represents a three argument operation that returns no result. Like {@link java.util.function.Consumer}, it is expected to operate via side effects.
 *
 * @param <T> The type of the first argument
 * @param <U> The type of the second argument
 * @param <V> The type of the third argument
 */
@FunctionalInterface
public interface TriConsumer<T, U, V> {

    /**
     * Performs this operation on the supplied arguments.
     * @param t the first argument
     * @param u the second argument
     * @param v the third argument
     */
    void accept(T t, U u, V v);

    /**
     * Returns a composed {@code TriConsumer} that first performs this operation, and then performs {@code after}'s operation. This functions the same as {@link java.util.function.BiConsumer#andThen(BiConsumer)}, just with {@code TriConsumer}s.
     * @param after Operation to perform after this one
     * @return A composed {@code TriConsumer} that performs this operation and then {@code after}'s operation.
     */
    @SuppressWarnings("unused")
    default TriConsumer<T, U, V> andThen(TriConsumer<T, U, V> after) {
        Objects.requireNonNull(after);
        return (t, u, v) -> {
            this.accept(t, u, v);
            after.accept(t, u, v);
        };
    }
}
