package yeelp.truthordare.model.dares;

import net.minecraft.entity.player.PlayerEntity;

public abstract class AbstractFailableDare extends AbstractDare {

    protected AbstractFailableDare(int duration) {
        super(duration);
    }

    protected abstract boolean hasFailed(PlayerEntity player);

    @Override
    protected boolean shouldEndEarly(PlayerEntity player) {
        return super.shouldEndEarly(player) || this.hasFailed(player);
    }
}
