package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.world.ServerWorld;

import java.util.Arrays;
import java.util.function.Consumer;

public interface WorldTickCallback extends Callback, Consumer<ServerWorld> {
    Event<WorldTickCallback> EVENT = EventFactory.createArrayBacked(WorldTickCallback.class, (listeners) -> (world) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.accept(world)));
}
