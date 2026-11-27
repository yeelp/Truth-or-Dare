package yeelp.truthordare.model.truths;

import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.model.AbstractTruthOrDare;

public abstract class AbstractTruth extends AbstractTruthOrDare implements ITruth {

    protected AbstractTruth(int duration) {
        super(duration);
    }

    @Override
    protected final boolean shouldEndEarly(PlayerEntity player) {
        return false;
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        //nothing
    }

    @Override
    public void apply(PlayerEntity player) {
        //nothing
    }

    @Override
    public void end(PlayerEntity player) {
        //nothing
    }
}