package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.util.TriFunction;

public interface PlayerDamageCallback extends Callback, TriFunction<PlayerEntity, DamageSource, Float, Float> {
    Event<PlayerDamageCallback> EVENT = EventFactory.createArrayBacked(PlayerDamageCallback.class, (listeners) -> (entity, source, damage) -> {
        float finalDamage = damage;
        for(PlayerDamageCallback callback : listeners) {
            finalDamage = callback.apply(entity, source, finalDamage);
        }
        return finalDamage;
    });
}
