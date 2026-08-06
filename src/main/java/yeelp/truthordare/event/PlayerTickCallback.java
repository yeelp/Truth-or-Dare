package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Arrays;
import java.util.function.Consumer;

@FunctionalInterface
public interface PlayerTickCallback extends Callback, Consumer<PlayerEntity> {
    Event<PlayerTickCallback> EVENT = EventFactory.createArrayBacked(PlayerTickCallback.class, (listeners) -> (player) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.accept(player)));
}
