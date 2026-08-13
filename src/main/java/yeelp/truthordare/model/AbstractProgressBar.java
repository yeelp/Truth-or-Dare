package yeelp.truthordare.model;

import net.minecraft.entity.boss.BossBar.Color;
import net.minecraft.entity.boss.BossBar.Style;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import yeelp.truthordare.util.PlayerUtils;

public abstract class AbstractProgressBar {

    protected final ServerBossBar bar;

    protected AbstractProgressBar(PlayerEntity player,  String name, Color color) {
        this.bar = new ServerBossBar(Text.literal(name), color, Style.NOTCHED_10);
        PlayerUtils.getServerPlayer(player).ifPresent(this.bar::addPlayer);
    }

    protected abstract float getPercent();

    protected abstract String getUpdatedText();

    /**
     * Tick this progress bar, and remove the player if it has expired
     * @return {@code true} if the bar is expired.
     */
    public final boolean tick() {
        this.bar.setPercent(this.getPercent());
        if(this.bar.getPercent() <= 0.0f) {
            this.dispose();
            return true;
        }
        this.bar.setName(Text.literal(this.getUpdatedText()));
        return false;
    }

    public final void dispose() {
        this.bar.getPlayers().forEach(this.bar::removePlayer);
    }
}
