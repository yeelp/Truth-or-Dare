package yeelp.truthordare.client.networking;

import com.google.common.collect.Maps;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import yeelp.truthordare.ModConsts.Networking;
import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.InitializationSide;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.model.IClientSideSyncable;
import yeelp.truthordare.network.StatusPayloadWithId;
import yeelp.truthordare.util.Tracker;

import java.util.Map;

@NeedsInitialization(name = TODInitialization.STATUS_PAYLOAD_RECEIVER, sides = {InitializationSide.CLIENT})
public final class StatusPayloadReceivers implements ClientPayloadReceiver<StatusPayloadWithId> {

    private static final Map<Class<?>, Tracker> MAPS = Maps.newHashMap();

    public static void addSyncable(Class<?> syncable) {
        MAPS.put(syncable, new Tracker());
    }

    public static boolean isTrackedClient(Class<?> clazz, PlayerEntity player) {
        return MAPS.get(clazz).tracked(player);
    }

    @Override
    public void handlePayload(StatusPayloadWithId statusPayloadWithId, Context ctx) {
        ctx.client().execute(() -> {
            PlayerEntity player = ctx.player();
            Tracker tracker = MAPS.get(IClientSideSyncable.IdentifierDistributor.getClass(statusPayloadWithId.id()));
            if(statusPayloadWithId.status()) {
                tracker.add(player);
            }
            else {
                tracker.remove(player);
            }
        });
    }

    @Override
    public Identifier getID() {
        return Networking.STATUS_ID;
    }

    @Initializer
    public static void init() {
        new StatusPayloadReceivers().register();
    }
}
