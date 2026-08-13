package yeelp.truthordare.model;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

public abstract class AbstractTruthOrDare implements ITruthOrDare {

    private static final String DURATION_KEY = "duration";
    private int duration;

    protected AbstractTruthOrDare(int duration) {
        this.duration = duration;
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt(DURATION_KEY, this.duration);
        return nbt;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        this.duration = nbt.getInt(DURATION_KEY, 0);
    }

    @Override
    public int durationRemaining() {
        return this.duration;
    }

    @Override
    public void tick(PlayerEntity player) {
        if(--this.duration <= 0) {
            this.end(player);
        }
        else {
            this.tickAdditionalEffectLogic(player);
            if(this.shouldEndEarly(player)) {
                this.duration = 0;
                this.end(player);
            }
        }
    }

    /**
     * Perform any additional operations this effect needs.
     * @param player player whose under this effect
     */
    protected abstract void tickAdditionalEffectLogic(PlayerEntity player);

    /**
     * Should the truth or dare end early?
     * @param player player whose state should be checked
     * @return {@code true} if the truth or dare should end early.
     */
    protected abstract boolean shouldEndEarly(PlayerEntity player);
}
