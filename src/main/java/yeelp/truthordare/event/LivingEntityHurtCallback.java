package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import yeelp.truthordare.util.TriFunction;

@FunctionalInterface
public interface LivingEntityHurtCallback extends Callback, TriFunction<LivingEntity, DamageSource, Float, Float> {
    Event<LivingEntityHurtCallback> EVENT = EventFactory.createArrayBacked(LivingEntityHurtCallback.class, (listeners) -> (target, source, amount) -> {
        float finalAmount = amount;
        for(LivingEntityHurtCallback callback : listeners) {
            finalAmount = callback.apply(target, source, finalAmount);
        }
        return finalAmount;
    });
}
