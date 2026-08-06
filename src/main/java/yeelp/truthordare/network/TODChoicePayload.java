package yeelp.truthordare.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import yeelp.truthordare.ModConsts.Networking;
import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;

@NeedsInitialization(name = TODInitialization.CHOICE_PAYLOAD)
public record TODChoicePayload(TruthOrDareNetworkInfo left, TruthOrDareNetworkInfo right) implements TODPayload {
    public static final Id<TODChoicePayload> ID = new Id<>(Networking.CHOICE_ID);
    public static final PacketCodec<RegistryByteBuf, TODChoicePayload> CODEC = PacketCodec.tuple(TruthOrDareNetworkInfo.CODEC, TODChoicePayload::left, TruthOrDareNetworkInfo.CODEC, TODChoicePayload::right, TODChoicePayload::new);

    public TODChoicePayload(TruthOrDareNetworkInfo choice) {
        this(choice, choice);
    }

    @Initializer
    public static void initialize() {
        PayloadTypeRegistry.playS2C().register(ID, CODEC);
        PayloadTypeRegistry.playC2S().register(ID, CODEC);
    }

    @Override
    public void onSendCallback(TODPayload payload, ServerPlayerEntity player) {
        //nothing
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
