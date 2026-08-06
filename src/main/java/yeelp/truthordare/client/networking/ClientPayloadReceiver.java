package yeelp.truthordare.client.networking;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.packet.CustomPayload.Id;
import net.minecraft.util.Identifier;
import yeelp.truthordare.network.TODPayload;

public interface ClientPayloadReceiver<T extends TODPayload> {
    void handlePayload(T t, ClientPlayNetworking.Context ctx);

    Identifier getID();

    default void register() {
        ClientPlayNetworking.registerGlobalReceiver(new Id<>(this.getID()), this::handlePayload);
    }
}
