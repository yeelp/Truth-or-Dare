package yeelp.truthordare.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;

public interface TODPayload extends CustomPayload {

    default void send(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, this);
        this.onSendCallback(this, player);
    }

    void onSendCallback(TODPayload payload, ServerPlayerEntity player);
}
