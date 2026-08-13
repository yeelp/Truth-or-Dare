package yeelp.truthordare.model;

import com.google.common.collect.Maps;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.include.com.google.common.collect.Lists;
import yeelp.truthordare.api.TODAPI;

import java.util.List;
import java.util.Map;

public final class PlayerProgressBarManager {
    private final Map<TruthOrDareRegistryEntry, AbstractProgressBar> bars = Maps.newHashMap();
    private GracePeriodProgressBar graceBar;
    private final PlayerEntity player;

    PlayerProgressBarManager(PlayerEntity player) {
        this.player = player;
        PlayerTruthOrDareEffectState state = TODAPI.accessor.getPlayerTruthOrDareEffectState(player);
        this.setGracePeriodBar(state.getInitialGracePeriod());
        state.forEach(this::setTruthOrDareBar);
    }

    public void setGracePeriodBar(int ticks) {
        if(this.graceBar != null) {
            this.graceBar.dispose();
        }
        this.graceBar = new GracePeriodProgressBar(ticks, this.player);
    }

    public void setTruthOrDareBar(ITruthOrDare tod) {
        AbstractProgressBar bar = this.bars.put(TruthOrDareRegistry.getEntry(tod), new TruthOrDareProgressBar(tod, this.player));
        if(bar != null) {
            bar.dispose();
        }
    }

    public void tick() {
        if(this.graceBar != null) {
            if(this.graceBar.tick()) {
                this.graceBar = null;
            }
            else if(!this.bars.isEmpty()) {
                this.graceBar.hide();
            }
            else {
                this.graceBar.unhide();
            }
        }
        List<TruthOrDareRegistryEntry> toRemove = Lists.newArrayList();
        this.bars.forEach((entry, bar) -> {
            if(bar.tick()) {
                toRemove.add(entry);
            }
        });
        toRemove.forEach(this.bars::remove);
    }
}
