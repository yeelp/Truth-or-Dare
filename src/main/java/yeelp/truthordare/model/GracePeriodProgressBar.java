package yeelp.truthordare.model;

import net.minecraft.entity.boss.BossBar.Color;
import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.api.TODAPI;

public final class GracePeriodProgressBar extends AbstractProgressBar {
    private final int startingGracePeriod;

    public GracePeriodProgressBar(int startingGracePeriod, PlayerEntity player) {
        super(player, "Grace Period", Color.YELLOW);
        this.startingGracePeriod = startingGracePeriod;
    }

    @Override
    protected float getPercent() {
        return (float) TODAPI.accessor.getPlayerTruthOrDareEffectState(this.bar.getPlayers().iterator().next()).getGracePeriod() / this.startingGracePeriod;
    }

    @Override
    protected String getUpdatedText() {
        return "Grace Period";
    }

    public void hide() {
        this.bar.setVisible(false);
    }

    public void unhide() {
        this.bar.setVisible(true);
    }
}
