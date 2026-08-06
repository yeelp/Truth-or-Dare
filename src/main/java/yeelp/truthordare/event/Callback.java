package yeelp.truthordare.event;

import org.jetbrains.annotations.NotNull;

public interface Callback extends Comparable<Callback> {
    default int priority() {
        return 0;
    }

    @Override
    default int compareTo(@NotNull Callback o) {
        return -(this.priority() - o.priority());
    }
}
