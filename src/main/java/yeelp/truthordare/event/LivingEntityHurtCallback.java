package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

@FunctionalInterface
public interface LivingEntityHurtCallback extends Callback {
    Event<LivingEntityHurtCallback> EVENT = EventFactory.createArrayBacked(LivingEntityHurtCallback.class, (listeners) -> (target, source, amount) -> {
        float finalAmount = amount;
        for(LivingEntityHurtCallback callback : listeners) {
            finalAmount = callback.onHurt(target, source, finalAmount);
        }
        return finalAmount;
    });

    float onHurt(LivingEntity target, DamageSource source, float amount);
}
