package yeelp.truthordare.model.truths;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import yeelp.truthordare.event.EntityMoveCallback;
import yeelp.truthordare.event.LivingEntityAllowJumpCallback;
import yeelp.truthordare.model.IClientSideSyncable;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;

import java.util.ArrayList;
import java.util.List;

public final class ArachnophobiaTruth extends AbstractTruthAura implements EntityMoveCallback, LivingEntityAllowJumpCallback, IClientSideSyncable {
    private static final int DURATION = Lib.convertMinutesToTicks(3), RADIUS = 16;
    private static final String DESC = "You're afraid of spiders and can't get within %d blocks of ones you can see for %s.".formatted(RADIUS, Lib.convertTicksToTime(DURATION));

    public ArachnophobiaTruth() {
        super(DURATION, RADIUS);
    }

    @Override
    public String getName() {
        return "arachnophobia";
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
        return player.getEntityWorld().getRegistryKey() == World.OVERWORLD;
    }

    @Override
    public Vec3d updateMovement(Entity entity, Vec3d currentMovement, MovementType type) {
        Vec3d horizontalMovement = new Vec3d(currentMovement.x, 0, currentMovement.z);
        if(!(entity instanceof PlayerEntity player) || type != MovementType.SELF || horizontalMovement.length() == 0 || !this.isAffectedClient(player)) {
            return currentMovement;
        }
        BlockPos blockPos = entity.getBlockPos();
        Vec3d pos = new Vec3d(blockPos.getX(), 0, blockPos.getZ());
        List<Vec3d> seenSpidersPos = entity.getEntityWorld().getEntitiesByClass(SpiderEntity.class, this.getAura(player), player::canSee).stream().collect(ArrayList::new, (l, e) -> {
            BlockPos p = e.getBlockPos();
            l.add(new Vec3d(p.getX(), 0, p.getZ()));
        }, List::addAll);
        if(seenSpidersPos.isEmpty()) {
            return currentMovement;
        }
        Vec3d result = horizontalMovement;
        for(Vec3d spiderPos : seenSpidersPos) {
            Vec3d relativePos = spiderPos.subtract(pos);
            result = new Vec3d(relativePos.x * result.x >= 0 ? 0 : result.x, 0, relativePos.z * result.z >= 0 ? 0 : result.z);
        }
        return new Vec3d(result.x, currentMovement.y, result.z);
    }

    @Override
    public boolean test(LivingEntity livingEntity) {
        if(!(livingEntity instanceof PlayerEntity player) || !this.isAffectedClient(player)) {
            return false;
        }
        return player.getEntityWorld().getEntitiesByClass(SpiderEntity.class, this.getAura(player), player::canSee).stream().map((s) -> s.getBlockPos().getY()).anyMatch((y) -> y > player.getEyeY());
    }

    @Override
    public TruthOrDareRegistryEntry getRegistryEntry() {
        return TruthsAndDares.ARACHNOPHOBIA;
    }
}
