package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.minecraft.entity.player.PlayerEntity;

@FunctionalInterface
public interface PlayerTickCallback extends SingleCallback<PlayerEntity> {
    Event<PlayerTickCallback> EVENT = EventManager.getInstance().createEvent(PlayerTickCallback.class);
}
