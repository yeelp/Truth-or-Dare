package yeelp.truthordare.util;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * A three argument predicate that produces a boolean. Functions similar to {@link java.util.function.BiPredicate}.
 *
 * @param <T> The type of the first argument
 * @param <U> The type of the second argument
 * @param <V> The type of the third argument
 */
@FunctionalInterface
public interface TriPredicate<T, U, V> {
    /**
     * Evaluates this predicate on the given arguments.
     *
     * @param t the first input
     * @param u the second input
     * @param v the third input
     * @return {@code true} if the arguments match the predicate, otherwise {@code false}
     */
    boolean test(T t, U u, V v);

    /**
     * Returns a composed predicate that represents the short-circuiting logical AND of this predicate and another. When the result is evaluated, if this predicate is {@code false}, {@code other} is not evaluated.
     * <p>
     * Any exceptions thrown during evaluation of either predicate are relayed to the caller; if the evaluation of this predicate throws an exception, {@code other} is not evaluated.
     *
     * @param other the other predicate to logically AND with this one.
     * @return a composed predicate that represents the short-circuiting logical AND of this predicate and the {@code other} predicate.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @NotNull
    default TriPredicate<T, U, V> and(@NotNull TriPredicate<? super T, ? super U, ? super V> other) {
        Objects.requireNonNull(other);
        return (t, u, v) -> this.test(t, u, v) && other.test(t, u, v);
    }

    /**
     * Returns a composed predicate that represents the short-circuiting logical OR of this predicate and another. When the result is evaluated, if this predicate is {@code true}, {@code other} is not evaluated.
     * <p>
     * Any exceptions thrown during evaluation of either predicate are relayed to the caller; if the evaluation of this predicate throws an exception, {@code other} is not evaluated.
     *
     * @param other the other predicate to logically OR with this one.
     * @return a composed predicate that represents the short-circuiting logical OR of this predicate and the {@code other} predicate.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @NotNull
    default TriPredicate<T, U, V> or(@NotNull TriPredicate<? super T, ? super U, ? super V> other) {
        Objects.requireNonNull(other);
        return (t, u, v) -> this.test(t, u, v) || other.test(t, u, v);
    }

    /**
     * Returns a predicate that is the logical negation of this one.
     *
     * @return a predicate that is the logical negation of this one.
     */
    @NotNull
    default TriPredicate<T, U, V> negate() {
        return (t, u, v) -> !this.test(t, u, v);
    }

    /**
     * Returns a predicate that is the logical negation of the supplied predicate; accomplished using {@link TriPredicate#negate()}.
     *
     * @param target predicate to negate
     * @param <T>    the type of the first argument
     * @param <U>    the type of the second argument
     * @param <V>    the type of the third argument
     * @return A predicate that negates the target predicate.
     */
    @SuppressWarnings("unchecked")
    @NotNull
    static <T, U, V> TriPredicate<T, U, V> not(@NotNull TriPredicate<? super T, ? super U, ? super V> target) {
        Objects.requireNonNull(target);
        return (TriPredicate<T, U, V>) target.negate();
    }
}
