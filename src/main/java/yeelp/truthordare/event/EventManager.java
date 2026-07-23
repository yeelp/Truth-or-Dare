package yeelp.truthordare.event;


import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import java.util.Arrays;
import java.util.function.BiConsumer;

public final class EventManager {

    private static EventManager instance;

    public static EventManager getInstance() {
        return instance == null ? instance = new EventManager() : instance;
    }

    @SuppressWarnings("unchecked")
    public <T, C extends SingleCallback<T>> Event<C> createEvent(Class<C> clazz, BiConsumer<C, T> action) {
        return EventFactory.createArrayBacked(clazz, (listeners) -> (C) (SingleCallback<T>) (t) -> Arrays.stream(listeners).sorted().forEach((callback) -> action.accept(callback, t)));
    }

    public <T, C extends SingleCallback<T>> Event<C> createEvent(Class<C> clazz) {
        return this.createEvent(clazz, SingleCallback::accept);
    }
}
