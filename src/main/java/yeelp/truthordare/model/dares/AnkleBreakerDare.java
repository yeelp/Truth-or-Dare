package yeelp.truthordare.model.dares;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityHurtCallback;
import yeelp.truthordare.util.Lib;

import java.util.Optional;

public final class AnkleBreakerDare extends AbstractDare implements LivingEntityHurtCallback {

    private static final int DURATION = Lib.convertSecondsToTicks(45), FALL_MIN = 10, FALL_MAX = 20;
    private static final String DESC_TEMPLATE = "Take at least %%s damage from a single fall within %s.".formatted(Lib.convertTicksToTime(DURATION)), THRESHOLD_KEY = "threshold";
    private byte threshold;

    public AnkleBreakerDare() {
        super(DURATION);
        this.threshold = (byte) Lib.getRNG().nextInt(FALL_MIN, FALL_MAX);
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        nbt.putByte(THRESHOLD_KEY, this.threshold);
        return nbt;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.threshold = nbt.getByte(THRESHOLD_KEY).orElseGet(() -> (byte) Lib.getRNG().nextInt(FALL_MIN, FALL_MAX));
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.of("%s: Take %d fall damage at once".formatted(this.getDisplayName(), this.threshold));
    }

    @Override
    public String getName() {
        return "anklebreaker";
    }

    @Override
    public String getDescription() {
        return DESC_TEMPLATE.formatted(this.threshold);
    }

    @Override
    public void registerCallbacks() {
        LivingEntityHurtCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    @Override
    public String getDisplayName() {
        return "Ankle Breaker";
    }

    @Override
    public Float apply(LivingEntity livingEntity, DamageSource damageSource, Float damage) {
        if(!damageSource.isOf(DamageTypes.FALL) || !(livingEntity instanceof PlayerEntity)) {
            return damage;
        }
        TODAPI.accessor.getTruthOrDare((PlayerEntity) livingEntity, AnkleBreakerDare.class).ifPresent((dare) -> {
            if(dare.threshold <= damage) {
                dare.markCompleted();
            }
        });
        return damage;
    }
}
