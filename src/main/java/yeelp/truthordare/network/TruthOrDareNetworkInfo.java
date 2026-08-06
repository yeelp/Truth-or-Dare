package yeelp.truthordare.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.model.TruthOrDareRegistry;

public record TruthOrDareNetworkInfo(String id, String description) {
    public static final PacketCodec<RegistryByteBuf, TruthOrDareNetworkInfo> CODEC = PacketCodec.tuple(PacketCodecs.STRING, TruthOrDareNetworkInfo::id, PacketCodecs.STRING, TruthOrDareNetworkInfo::description, TruthOrDareNetworkInfo::new);

    public TruthOrDareNetworkInfo(ITruthOrDare tod) {
        this(tod.getName(), tod.getDescription());
    }

    public boolean isTruth() {
        return TruthOrDareRegistry.getEntry(this.id).isTruth();
    }

    public boolean isDare() {
        return !this.isTruth();
    }
}
