package yeelp.truthordare.util;

import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Lib {

    private static final Random RNG = new Random();

    /**
     * Get a random element from a List
     * @param lst the list of elements
     * @return A random element in the list. Will throw {@link IllegalArgumentException} if the list is empty.
     * @param <T> The type of elements in the list.
     */
    public static <T> T getRandomElementFrom(List<T> lst) {
        return getRandomElementFrom(lst, RNG);
    }

    /**
     * Get a random element from a List
     * @param lst the list of elements
     * @param rand The source of randomness
     * @return A random element in the list. Will throw {@link IllegalArgumentException} if the list is empty.
     * @param <T> The type of elements in the list.
     */
    public static <T> T getRandomElementFrom(List<T> lst, Random rand) {
        return checkThenDo(lst, () -> "List is empty!", List::isEmpty, (l) -> l.get(rand.nextInt(l.size())));
    }

    private static <T, U> U checkThenDo(T t, Supplier<String> exceptionMsg, Predicate<T> p, Function<T, U> f) {
        if(p.test(t)) {
            throw new IllegalArgumentException(exceptionMsg.get());
        }
        return f.apply(t);
    }

    /**
     * Convert seconds to in game ticks.
     * @param seconds number of seconds
     * @return The number of ticks that make up the seconds given.
     */
    public static int convertSecondsToTicks(int seconds) {
        return seconds * 20;
    }

    /**
     * Convert minutes to in game ticks.
     * @param minutes number of minutes
     * @return The number of ticks that make up the minutes given.
     */
    public static int convertMinutesToTicks(int minutes) {
        return convertSecondsToTicks(60 * minutes);
    }

    /**
     * Convert minutes and seconds to in game ticks
     * @param minutes number of minutes
     * @param seconds number of seconds
     * @return The number of ticks that make up the time given.
     */
    public static int convertMinutesAndSecondsToTicks(int minutes, int seconds) {
        return convertMinutesToTicks(minutes) + convertSecondsToTicks(seconds);
    }
}
