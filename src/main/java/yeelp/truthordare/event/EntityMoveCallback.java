package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;

import java.util.Arrays;

@FunctionalInterface
public interface EntityMoveCallback extends Callback {
    Event<EntityMoveCallback> EVENT = EventFactory.createArrayBacked(EntityMoveCallback.class, (listeners) -> (entity, input, type) -> {
        Vec3d result = input;
        for(EntityMoveCallback callback : Arrays.stream(listeners).sorted().toList()) {
            result = callback.updateMovement(entity, result, type);
        }
        return result;
    });

    Vec3d updateMovement(Entity entity, Vec3d currentMovement, MovementType type);
}
