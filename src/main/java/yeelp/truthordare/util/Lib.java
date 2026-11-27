package yeelp.truthordare.util;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class Lib {

    private static final Random RNG = new Random();

    /**
     * Get a random element from a Collection.
     *
     * @param collection Collection to retrieve an element from.
     * @param <T>        The type of elements stored in the collection.
     * @return A random element from the collection. Will throw {@link IllegalArgumentException} if the collection is empty.
     */
    public static <T> T getRandomElementFrom(Collection<T> collection) {
        return getRandomElementFrom(collection, RNG);
    }

    /**
     * Get a random element from a Collection.
     *
     * @param collection Collection to retrieve an element from.
     * @param rand       Source of randomness.
     * @param <T>        The type of elements stored in the collection.
     * @return A random element from the collection. Will throw {@link IllegalArgumentException} if the collection is empty.
     */
    public static <T> T getRandomElementFrom(Collection<T> collection, Random rand) {
        return collection.stream().skip(rand.nextInt(collection.size())).findFirst().orElseThrow(() -> new IllegalArgumentException("Collection is empty!"));
    }

    /**
     * Get a random element from a List.
     *
     * @param lst The list of elements.
     * @param <T> The type of elements in the list.
     * @return A random element in the list. Will throw {@link IllegalArgumentException} if the list is empty.
     */
    public static <T> T getRandomElementFrom(List<T> lst) {
        return getRandomElementFrom(lst, RNG);
    }

    /**
     * Get a random element from a List.
     *
     * @param lst  The list of elements.
     * @param rand The source of randomness.
     * @param <T>  The type of elements in the list.
     * @return A random element in the list. Will throw {@link IllegalArgumentException} if the list is empty.
     */
    public static <T> T getRandomElementFrom(List<T> lst, Random rand) {
        return checkThenDo(lst, () -> "List is empty!", List::isEmpty, (l) -> l.get(rand.nextInt(l.size())));
    }

    /**
     * Get a random element from an array.
     *
     * @param ts  The array of elements.
     * @param <T> The type of elements in the array.
     * @return A random element from the array. Will throw {@link IllegalArgumentException} if the array is empty.
     */
    public static <T> T getRandomElementFrom(T[] ts) {
        return getRandomElementFrom(ts, RNG);
    }

    /**
     * Get a random element from an array.
     *
     * @param ts   The array of elements.
     * @param rand The source of randomness.
     * @param <T>  The type of elements in the array.
     * @return A random element from the array. Will throw {@link IllegalArgumentException} if the array is empty.
     */
    public static <T> T getRandomElementFrom(T[] ts, Random rand) {
        return checkThenDo(ts, () -> "Array is empty!", (a) -> a.length == 0, (a) -> a[rand.nextInt(a.length)]);
    }

    private static <T, U> U checkThenDo(T t, Supplier<String> exceptionMsg, Predicate<T> p, Function<T, U> f) {
        if(p.test(t)) {
            throw new IllegalArgumentException(exceptionMsg.get());
        }
        return f.apply(t);
    }

    /**
     * Convert seconds to in game ticks.
     *
     * @param seconds Number of seconds
     * @return The number of ticks that make up the seconds given.
     */
    public static int convertSecondsToTicks(int seconds) {
        return seconds * 20;
    }

    /**
     * Convert minutes to in game ticks.
     *
     * @param minutes Number of minutes
     * @return The number of ticks that make up the minutes given.
     */
    public static int convertMinutesToTicks(int minutes) {
        return convertSecondsToTicks(60 * minutes);
    }

    /**
     * Convert minutes and seconds to in game ticks
     *
     * @param minutes Number of minutes
     * @param seconds Number of seconds
     * @return The number of ticks that make up the time given.
     */
    public static int convertMinutesAndSecondsToTicks(int minutes, int seconds) {
        return convertMinutesToTicks(minutes) + convertSecondsToTicks(seconds);
    }

    /**
     * Convert a time in ticks to a string message in minutes and seconds.
     *
     * @param ticks A time in ticks
     * @return A string message displaying how much time corresponds to {@code ticks}.
     */
    public static String convertTicksToTime(int ticks) {
        float seconds = ticks / 20.0f;
        float minutes = seconds / 60.f;
        int floorMinutes = (int) minutes;
        StringBuilder sb = new StringBuilder();
        if(floorMinutes > 0) {
            appendPotentiallyPluralTimeUnits(sb, floorMinutes, "minute");
            if(floorMinutes == minutes) {
                return sb.toString();
            }
            sb.append(" and ");
        }
        int secondsLeft = Math.round(seconds) - floorMinutes * 60;
        appendPotentiallyPluralTimeUnits(sb, secondsLeft, "second");
        return sb.toString();
    }

    /**
     * Get a static {@link Random} instance. Multiple calls to this method will return the same reference.
     *
     * @return An instance of Random.
     */
    public static Random getRNG() {
        return RNG;
    }

    @SafeVarargs
    public static <T, U> Set<T> collectToSet(Function<U, T> converter, U... us) {
        return Arrays.stream(us).map(converter).collect(Collectors.toSet());
    }

    private static void appendPotentiallyPluralTimeUnits(StringBuilder sb, int time, String units) {
        sb.append(time).append(' ').append(units);
        if(time > 1) {
            sb.append('s');
        }
    }
}
