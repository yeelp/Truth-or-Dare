package yeelp.truthordare.model.dares;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import yeelp.truthordare.ModConfig;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.model.AbstractTruthOrDare;

public abstract class AbstractDare extends AbstractTruthOrDare implements IDare {

    private static final String COMPLETED_KEY = "isCompleted";
    private boolean completed = false;

    protected AbstractDare(int duration) {
        super(duration);
    }

    @Override
    public void markCompleted() {
        this.completed = true;
    }

    @Override
    public boolean isCompleted() {
        return this.completed;
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        nbt.putBoolean(COMPLETED_KEY, this.completed);
        return nbt;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.completed = nbt.getBoolean(COMPLETED_KEY, false);
    }

    @Override
    public final void end(PlayerEntity player) {
        if(!this.isCompleted()) {
            ModConfig.getInstance().game.difficultyMode.option().onFailedDare(player);
        }
        else {
            TODAPI.mutator.modifyEffectState(player, (ptodes) -> ptodes.grantGracePeriod(ModConfig.getInstance().game.gracePeriodOnCompletedDare.option()));
        }
    }

    @Override
    protected final boolean shouldEndEarly(PlayerEntity player) {
        return this.isCompleted();
    }
}
