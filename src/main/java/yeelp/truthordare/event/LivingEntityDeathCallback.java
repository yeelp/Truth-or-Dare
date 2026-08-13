package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;

import java.util.Arrays;

@FunctionalInterface
public interface LivingEntityDeathCallback extends Callback {
    Event<LivingEntityDeathCallback> EVENT = EventFactory.createArrayBacked(LivingEntityDeathCallback.class, (listeners) -> (world, target, src) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.onDeath(world, target, src)));

    void onDeath(ServerWorld world, LivingEntity target, DamageSource src);
}
