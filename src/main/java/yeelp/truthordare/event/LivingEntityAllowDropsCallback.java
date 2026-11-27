package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

import java.util.Arrays;
import java.util.function.BiPredicate;

public interface LivingEntityAllowDropsCallback extends Callback, BiPredicate<LivingEntity, DamageSource> {
    Event<LivingEntityAllowDropsCallback> EVENT = EventFactory.createArrayBacked(LivingEntityAllowDropsCallback.class, (listeners) -> (entity, source) -> Arrays.stream(listeners).sorted().map((callback) -> callback.test(entity, source)).reduce(Boolean::logicalOr).orElse(false));
}
