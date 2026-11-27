package yeelp.truthordare.model.truths;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

public abstract class AbstractIntervalTruth extends AbstractTruth {
    private int interval;
    private static final String INTERVAL_KEY = "INTERVAL";

    protected AbstractIntervalTruth(int duration, int interval) {
        super(duration);
        this.interval = interval;
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        nbt.putInt(INTERVAL_KEY, this.interval);
        return nbt;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.interval = nbt.getInt(INTERVAL_KEY, 1);
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        if(this.durationRemaining() % this.interval == 0) {
            this.apply(player);
        }
    }
}
