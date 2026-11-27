package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.SpawnHelper.Checker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.event.EntitySpawnCallbacks.ValidEntitySpawnConditionsCallback;
import yeelp.truthordare.model.truths.NoRestrictionsTruth;

@Mixin(SpawnHelper.class)
public abstract class SpawnHelperMixin {
    @Inject(method = "isValidSpawn", at = @At("HEAD"), cancellable = true)
    private static void overrideSpawn(ServerWorld world, MobEntity mob, double squaredDistance, CallbackInfoReturnable<Boolean> cir) {
        if(ValidEntitySpawnConditionsCallback.EVENT.invoker().isSpawnConditionAllowed(world, mob)) {
            cir.setReturnValue(true);
        }
    }

    @ModifyVariable(method = "spawnEntitiesInChunk(Lnet/minecraft/entity/SpawnGroup;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/world/chunk/Chunk;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/SpawnHelper$Checker;Lnet/minecraft/world/SpawnHelper$Runner;)V", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private static Checker alterSpawnCheck(Checker checker, @Local(argsOnly = true) ServerWorld world, @Local(argsOnly = true) BlockPos pos) {
        return NoRestrictionsTruth.getOverrideChecker(checker, world, pos);
    }
}
