package yeelp.truthordare.model;

import net.minecraft.entity.boss.BossBar.Color;
import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.model.dares.IDare;

import java.util.Optional;

public final class TruthOrDareProgressBar extends AbstractProgressBar {
    private final TruthOrDareRegistryEntry entry;
    private final int startingDuration;

    public TruthOrDareProgressBar(ITruthOrDare tod, PlayerEntity player) {
        super(player, tod.isDare() ? ((IDare) tod).getProgressBarText().orElse(tod.getDisplayName()) : tod.getDisplayName(), tod.isTruth() ? Color.GREEN : Color.RED);
        this.startingDuration = (this.entry = TruthOrDareRegistry.getEntry(tod)).createTruthOrDare().durationRemaining();
    }

    @Override
    protected float getPercent() {
        return (float) this.getTruthOrDare().map(ITruthOrDare::durationRemaining).orElse(0) / this.startingDuration;
    }

    @Override
    protected String getUpdatedText() {
        return this.getTruthOrDare().map((tod) -> tod.isDare() ? ((IDare) tod).getProgressBarText().orElse(tod.getDisplayName()) : tod.getDisplayName()).orElse(this.entry.getName());
    }

    private Optional<? extends ITruthOrDare> getTruthOrDare() {
        return TODAPI.accessor.getTruthOrDare(this.bar.getPlayers().iterator().next(), this.entry.getEntryClass());
    }
}
