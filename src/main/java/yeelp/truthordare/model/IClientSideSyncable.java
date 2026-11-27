package yeelp.truthordare.model;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import yeelp.truthordare.TruthOrDare;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.client.networking.StatusPayloadReceivers;
import yeelp.truthordare.event.PlayerTickCallback;
import yeelp.truthordare.network.StatusPayloadWithId;
import yeelp.truthordare.network.TODPayload;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.Tracker;

import java.util.Map;

public interface IClientSideSyncable extends PlayerTickCallback {
    @Override
    default void accept(PlayerEntity player) {
        if(PlayerUtils.isPlayerWorldClient(player)) {
            return;
        }
        Tracker tracker = TrackerDistributor.getTracker(this.getClass());
        boolean tracked = tracker.tracked(player);
        boolean active = TODAPI.accessor.isTruthOrDareActive(player, this.getRegistryEntry());
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
        if(tracked != active) {
            //if tracked, it's not active, so it should be removed. otherwise, it should be added.
            this.getPayload(tracked).send(serverPlayer);
            if(tracked) {
                tracker.remove(player);
            }
            else {
                tracker.add(player);
            }
        }
    }

    TruthOrDareRegistryEntry getRegistryEntry();

    default TODPayload getPayload(boolean isBeingRemoved) {
        return new StatusPayloadWithId(!isBeingRemoved, IdentifierDistributor.getIdentifier(this.getClass()));
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    default boolean isAffectedClient(PlayerEntity player) {
        return StatusPayloadReceivers.isTrackedClient(this.getClass(), player);
    }

    @Override
    default int priority() {
        return -1;
    }

    default void register() {
        PlayerTickCallback.EVENT.register(this);
    }

    class IdentifierDistributor {
        private static final BiMap<Class<?>, Identifier> MAP = HashBiMap.create();

        static Identifier getIdentifier(Class<?> clazz) {
            return MAP.computeIfAbsent(clazz, (c) -> TruthOrDare.createIdentifier(c.getSimpleName().toLowerCase()));
        }

        public static Class<?> getClass(Identifier id) {
            return MAP.inverse().get(id);
        }
    }

    class TrackerDistributor {
        private static final Map<Class<?>, Tracker> MAP = Maps.newHashMap();

        static Tracker getTracker(Class<?> clazz) {
            return MAP.computeIfAbsent(clazz, (c) -> new Tracker());
        }
    }
}
