package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.WorldView;

import java.util.Arrays;

public final class EntitySpawnCallbacks {
    public interface ForceEntitySpawnCallback {
        Event<ForceEntitySpawnCallback> EVENT = EventFactory.createArrayBacked(ForceEntitySpawnCallback.class, (listeners) -> (type, world, reason, pos) -> Arrays.stream(listeners).sorted().reduce(false, (b, callback) -> b || callback.shouldForceEntitySpawn(type, world, reason, pos), Boolean::logicalOr));

        boolean shouldForceEntitySpawn(EntityType<?> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos);
    }

    public interface ValidEntitySpawnPosCallback {
        Event<ValidEntitySpawnPosCallback> EVENT = EventFactory.createArrayBacked(ValidEntitySpawnPosCallback.class, (listeners) -> (type, world, pos) -> Arrays.stream(listeners).sorted().reduce(false, (b, callback) -> b || callback.isSpawnPosAllowed(type, world, pos), Boolean::logicalOr));

        boolean isSpawnPosAllowed(EntityType<?> type, WorldView world, BlockPos pos);
    }

    public interface ValidEntitySpawnConditionsCallback {
        Event<ValidEntitySpawnConditionsCallback> EVENT = EventFactory.createArrayBacked(ValidEntitySpawnConditionsCallback.class, (listeners) -> (world, mob) -> Arrays.stream(listeners).sorted().reduce(false, (b, callback) -> b || callback.isSpawnConditionAllowed(world, mob), Boolean::logicalOr));

        boolean isSpawnConditionAllowed(ServerWorld world, MobEntity mob);
    }

    public interface EntitySpawnCallback extends ForceEntitySpawnCallback, ValidEntitySpawnPosCallback, ValidEntitySpawnConditionsCallback {
        static void register(EntitySpawnCallback callback) {
            ForceEntitySpawnCallback.EVENT.register(callback);
            ValidEntitySpawnPosCallback.EVENT.register(callback);
            ValidEntitySpawnConditionsCallback.EVENT.register(callback);
        }
    }
}
