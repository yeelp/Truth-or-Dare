package yeelp.truthordare.model.dares;

import com.google.common.collect.Maps;
import net.minecraft.block.entity.SculkShriekerWarningManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.BiomeKeys;
import org.jetbrains.annotations.NotNull;
import yeelp.truthordare.util.Lib;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public final class PrisonWardenDare extends AbstractDareWithUUID {
    public static final int DURATION = Lib.convertMinutesToTicks(6);
    public static final String DISPLAY_NAME = "Prison Warden",
            DESC = "Wake up a Warden in %s.".formatted(Lib.convertTicksToTime(DURATION)),
            DISPLAY_TEMPLATE = "%s: %%d more shriek%%s to go".formatted(DISPLAY_NAME);
    private static final ShriekerListenerManager TRACKED_PLAYERS = new ShriekerListenerManager();

    public PrisonWardenDare() {
        super(DURATION);
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        if(!TRACKED_PLAYERS.hasPlayer(player)) {
            TRACKED_PLAYERS.add(new ShriekerListener(player, this));
        }
    }

    @Override
    public Optional<String> getProgressBarText() {
        int left = TRACKED_PLAYERS.getFromDare(this).map((listener) -> Math.max(4 - listener.getPlayer().getSculkShriekerWarningManager().map(SculkShriekerWarningManager::getWarningLevel).orElse(0), 1)).orElse(4);
        return Optional.of(DISPLAY_TEMPLATE.formatted(left, left > 1 ? "s": ""));
    }

    @Override
    public String getName() {
        return "prisonwarden";
    }

    @Override
    public String getDisplayName() {
        return "Prison Warden";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        //nothing
    }

    @Override
    public void end(PlayerEntity player) {
        super.end(player);
        TRACKED_PLAYERS.getFromPlayer(player).ifPresent(TRACKED_PLAYERS::remove);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return player.getEntityWorld().getBiome(new BlockPos(player.getBlockX(), -50, player.getBlockZ())).getKey().filter(BiomeKeys.DEEP_DARK::equals).isPresent();
    }

    @Override
    public void apply(PlayerEntity player) {
        TRACKED_PLAYERS.add(new ShriekerListener(player, this));
    }

    public static Iterable<ShriekerListener> getListeners() {
        return TRACKED_PLAYERS;
    }

    public record ShriekerListener(UUID uuidPlayer, UUID uuidDare, Supplier<PlayerEntity> retrievePlayer) {
        public PlayerEntity getPlayer() {
            return this.retrievePlayer.get();
        }

        public ShriekerListener(PlayerEntity player, PrisonWardenDare dare) {
            this(player.getUuid(), dare.getUUID(), () -> player);
        }
    }

    private static final class ShriekerListenerManager implements Iterable<ShriekerListener> {
        private final Map<UUID, ShriekerListener> playerToListenerMap = Maps.newHashMap(), dareToListenerMap = Maps.newHashMap();

        void add(ShriekerListener listener) {
            this.dareToListenerMap.put(listener.uuidDare, listener);
            this.playerToListenerMap.put(listener.uuidPlayer, listener);
        }

        void remove(ShriekerListener listener) {
            this.dareToListenerMap.remove(listener.uuidDare);
            this.playerToListenerMap.remove(listener.uuidPlayer);
        }

        boolean hasPlayer(PlayerEntity player) {
            return this.playerToListenerMap.containsKey(player.getUuid());
        }

        Optional<ShriekerListener> getFromPlayer(PlayerEntity player) {
            return this.getFromPlayer(player.getUuid());
        }

        Optional<ShriekerListener> getFromPlayer(UUID uuidPlayer) {
            return get(uuidPlayer, this.playerToListenerMap);
        }

        Optional<ShriekerListener> getFromDare(PrisonWardenDare dare) {
            return getFromDare(dare.getUUID());
        }

        Optional<ShriekerListener> getFromDare(UUID uuidDare) {
            return get(uuidDare, this.dareToListenerMap);
        }

        private static Optional<ShriekerListener> get(UUID uuid, Map<UUID, ShriekerListener> map) {
            return Optional.ofNullable(map.get(uuid));
        }

        @Override
        public @NotNull Iterator<ShriekerListener> iterator() {
            return playerToListenerMap.values().iterator();
        }
    }
}
