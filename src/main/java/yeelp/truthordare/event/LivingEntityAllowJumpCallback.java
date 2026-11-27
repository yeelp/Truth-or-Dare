package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;

import java.util.Arrays;
import java.util.function.Predicate;

@FunctionalInterface
public interface LivingEntityAllowJumpCallback extends Predicate<LivingEntity> {
    Event<LivingEntityAllowJumpCallback> EVENT = EventFactory.createArrayBacked(LivingEntityAllowJumpCallback.class, (listeners) -> (player) -> Arrays.stream(listeners).sorted().reduce(false, (b, callback) -> b || callback.test(player), Boolean::logicalOr));
}
