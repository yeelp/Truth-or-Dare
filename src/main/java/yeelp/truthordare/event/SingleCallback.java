package yeelp.truthordare.event;

import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

@FunctionalInterface
public interface SingleCallback<T> extends Comparable<SingleCallback<T>>, Consumer<T> {

    default int priority() {
        return 0;
    }

    @Override
    default int compareTo(@NotNull SingleCallback<T> o) {
        return -(this.priority() - o.priority());
    }
}
