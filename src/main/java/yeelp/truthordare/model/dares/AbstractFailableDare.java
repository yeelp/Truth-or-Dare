package yeelp.truthordare.model.dares;

import net.minecraft.entity.player.PlayerEntity;

public abstract class AbstractFailableDare extends AbstractDare {

    private boolean failed = false;
    protected AbstractFailableDare(int duration) {
        super(duration);
    }

    protected boolean hasFailed() {
        return this.failed;
    }

    protected void markFailed() {
        this.failed = true;
    }

    @Override
    protected boolean shouldEndEarly(PlayerEntity player) {
        return super.shouldEndEarly(player) || this.hasFailed();
    }

    @Override
    public void end(PlayerEntity player) {
        if(!this.hasFailed()) {
            this.markCompleted();
        }
        super.end(player);
    }
}
