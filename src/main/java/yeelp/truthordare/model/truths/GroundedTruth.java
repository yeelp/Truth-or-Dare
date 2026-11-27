package yeelp.truthordare.model.truths;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import yeelp.truthordare.event.EntityMoveCallback;
import yeelp.truthordare.event.LivingEntityAllowJumpCallback;
import yeelp.truthordare.model.IClientSideSyncable;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;

public final class GroundedTruth extends AbstractTruth implements EntityMoveCallback, LivingEntityAllowJumpCallback, IClientSideSyncable {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(2,30);
    private static final String DESC = "You can't jump or move upwards for %s".formatted(Lib.convertTicksToTime(DURATION));

    public GroundedTruth() {
        super(DURATION);
    }

    @Override
    public boolean test(LivingEntity livingEntity) {
        return !(livingEntity instanceof PlayerEntity player) || this.isAffectedClient(player);
    }

    @Override
    public Vec3d updateMovement(Entity entity, Vec3d currentMovement, MovementType type) {
        if(!(entity instanceof PlayerEntity player) || type != MovementType.SELF || !this.isAffectedClient(player)) {
            return currentMovement;
        }
        return new Vec3d(currentMovement.x, Math.min(0, currentMovement.y), currentMovement.z);
    }

    @Override
    public String getName() {
        return "grounded";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        EntityMoveCallback.EVENT.register(this);
        LivingEntityAllowJumpCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    @Override
    public TruthOrDareRegistryEntry getRegistryEntry() {
        return TruthsAndDares.GROUNDED;
    }
}
