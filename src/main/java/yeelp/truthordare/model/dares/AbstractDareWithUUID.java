package yeelp.truthordare.model.dares;

import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

public abstract class AbstractDareWithUUID extends AbstractDare {
    protected static final String UUID_LEAST = "UUIDLeast", UUID_MOST = "UUIDMost";
    private UUID uuid;

    protected AbstractDareWithUUID(int duration) {
        super(duration);
        this.uuid = UUID.randomUUID();
    }

    @Override
    public NbtCompound writeToNbt() {
        return this.writeUUIDToNBT(super.writeToNbt());
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.uuid = new UUID(nbt.getLong(UUID_MOST, 0L), nbt.getLong(UUID_LEAST, 0L));
    }

    protected NbtCompound writeUUIDToNBT(NbtCompound nbt) {
        nbt.putLong(UUID_LEAST, this.uuid.getLeastSignificantBits());
        nbt.putLong(UUID_MOST, this.uuid.getMostSignificantBits());
        return nbt;
    }

    protected UUID getUUID() {
        return this.uuid;
    }
}
