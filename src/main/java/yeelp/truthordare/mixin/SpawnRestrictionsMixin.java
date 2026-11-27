package yeelp.truthordare.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.event.EntitySpawnCallbacks.ForceEntitySpawnCallback;
import yeelp.truthordare.event.EntitySpawnCallbacks.ValidEntitySpawnPosCallback;

@Mixin(SpawnRestriction.class)
public abstract class SpawnRestrictionsMixin {
    @Inject(method = "canSpawn", at = @At("HEAD"), cancellable = true)
    private static <T extends Entity> void forceSpawn(EntityType<T> type, ServerWorldAccess world, SpawnReason spawnReason, BlockPos pos, Random random, CallbackInfoReturnable<Boolean> cir) {
        if(ForceEntitySpawnCallback.EVENT.invoker().shouldForceEntitySpawn(type, world, spawnReason, pos)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isSpawnPosAllowed", at = @At("HEAD"), cancellable = true)
    private static void forceSpawnPos(EntityType<?> type, WorldView world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if(ValidEntitySpawnPosCallback.EVENT.invoker().isSpawnPosAllowed(type, world, pos)) {
            cir.setReturnValue(true);
        }
    }
}
