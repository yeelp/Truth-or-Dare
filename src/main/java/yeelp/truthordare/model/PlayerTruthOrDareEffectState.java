package yeelp.truthordare.model;

import com.google.common.collect.Maps;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.jetbrains.annotations.NotNull;
import yeelp.truthordare.ModConfig;

import java.util.Iterator;
import java.util.Map;

public final class PlayerTruthOrDareEffectState implements Iterable<ITruthOrDare> {

    private final Map<String, ITruthOrDare> activeEffects = Maps.newHashMap();
    private int gracePeriod;

    private static final String EFFECTS_KEY = "effects";
    private static final String GRACE_PERIOD_KEY = "gracePeriod";

    public PlayerTruthOrDareEffectState() {
        this.gracePeriod = ModConfig.getInstance().game.initialGracePeriod.option();
    }

    public PlayerTruthOrDareEffectState(NbtCompound nbt) {
        super();
        nbt.getInt(GRACE_PERIOD_KEY).ifPresent(integer -> this.gracePeriod = Math.max(0, integer));
        nbt.getCompound(EFFECTS_KEY).ifPresent((tag) -> tag.forEach((s, elem) -> this.activeEffects.put(s, TruthOrDareRegistry.createTruthOrDareFromNbt(s, (NbtCompound) elem))));
    }

    public void addNewEffect(PlayerEntity player, ITruthOrDare truthOrDare) {
        truthOrDare.apply(player);
        this.activeEffects.put(truthOrDare.getName(), truthOrDare);
    }

    public boolean isTruthOrDareActive(TruthOrDareRegistryEntry entry) {
        return this.activeEffects.containsKey(entry.getName());
    }

    public void removeTruthOrDare(ITruthOrDare truthOrDare) {
        this.activeEffects.remove(truthOrDare.getName());
    }

    public NbtCompound writeToNbt() {
        NbtCompound tag = new NbtCompound(), root = new NbtCompound();
        this.activeEffects.forEach((s, e) -> tag.put(s, e.writeToNbt()));
        root.put(EFFECTS_KEY, tag);
        root.putInt(GRACE_PERIOD_KEY, this.gracePeriod);
        return root;
    }

    public boolean hasGracePeriodExpired() {
        return this.gracePeriod <= 0;
    }

    public void tickGracePeriod() {
        this.gracePeriod--;
    }

    public void endGracePeriod() {
        this.gracePeriod = 0;
    }

    public void grantGracePeriod(int time) {
        this.gracePeriod = time;
    }

    public int getGracePeriod() {
        return this.gracePeriod;
    }

    public boolean isEmpty() {
        return this.activeEffects.isEmpty();
    }

    @Override
    public @NotNull Iterator<ITruthOrDare> iterator() {
        return this.activeEffects.values().iterator();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for(ITruthOrDare tod : this) {
            sb.append(String.format("(%s, %d)", tod.getName(), tod.durationRemaining()));
        }
        return String.format("Grace Period: %d, [%s]", this.gracePeriod, sb);
    }
}
