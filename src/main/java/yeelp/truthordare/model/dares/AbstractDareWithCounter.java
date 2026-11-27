package yeelp.truthordare.model.dares;

import net.minecraft.nbt.NbtCompound;

public abstract class AbstractDareWithCounter extends AbstractDare {

    private static final String REMAINING_KEY = "remaining";

    private int countLeft;

    protected AbstractDareWithCounter(int duration, int count) {
        super(duration);
        this.countLeft = count;
    }

    protected final void tickCounter() {
        if(--this.countLeft <= 0) {
            this.markCompleted();
        }
    }



    protected final int getCountLeft() {
        return this.countLeft;
    }

    protected final void setCountLeft(int count) {
        this.countLeft = count;
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        nbt.putInt(REMAINING_KEY, this.countLeft);
        return nbt;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.countLeft = nbt.getInt(REMAINING_KEY, 0);
    }
}
