package yeelp.truthordare.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import yeelp.truthordare.ModConsts.Networking;
import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.InitializationSide;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;

@NeedsInitialization(name = TODInitialization.STATUS_PAYLOAD, sides = {InitializationSide.SERVER})
public record StatusPayloadWithId(boolean status, Identifier id) implements TODPayload {
    public static final PacketCodec<RegistryByteBuf, StatusPayloadWithId> CODEC = PacketCodec.tuple(PacketCodecs.BOOLEAN, StatusPayloadWithId::status, PacketCodecs.codec(Identifier.CODEC), StatusPayloadWithId::id, StatusPayloadWithId::new);
    public static final Id<StatusPayloadWithId> ID = new Id<>(Networking.STATUS_ID);

    @Override
    public void onSendCallback(TODPayload payload, ServerPlayerEntity player) {
        //nothing
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    @Initializer
    public static void initialize() {
        PayloadTypeRegistry.playS2C().register(ID, CODEC);
    }
}
