package yeelp.truthordare.model;

import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateType;
import net.minecraft.world.World;
import yeelp.truthordare.ModConsts;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class ServerState extends PersistentState {

    private final Map<UUID, PlayerTruthOrDareEffectState> players = Maps.newHashMap();

    private static final Codec<ServerState> CODEC = NbtCompound.CODEC.comapFlatMap((nbt) -> DataResult.success(ServerState.createFromNbt(nbt)), ServerState::writeNbt);

    private static final PersistentStateType<ServerState> TYPE = new PersistentStateType<>(ModConsts.MODID, ServerState::new, CODEC, DataFixTypes.LEVEL);

    public NbtCompound writeNbt() {
        NbtCompound tag = new NbtCompound();
        this.players.forEach((uuid, ptodes) -> tag.put(uuid.toString(), ptodes.writeToNbt()));
        return tag;
    }

    public static ServerState createFromNbt(NbtCompound tag) {
        ServerState state = new ServerState();
        tag.forEach((s, elem) -> state.players.put(UUID.fromString(s), new PlayerTruthOrDareEffectState((NbtCompound) elem)));
        return state;
    }

    public PlayerTruthOrDareEffectState getEffectState(UUID uuid) {
        return this.players.computeIfAbsent(uuid, (u) -> new PlayerTruthOrDareEffectState());
    }

    public static ServerState getServerState(MinecraftServer server) {
        return Objects.requireNonNull(server.getWorld(World.OVERWORLD)).getPersistentStateManager().getOrCreate(TYPE);
    }
}
