package yeelp.truthordare.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCollisionHandler;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.LavaFluid;
import net.minecraft.fluid.WaterFluid;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yeelp.truthordare.ModConsts.TODMixin;
import yeelp.truthordare.util.FluidBehaviourSwapper;

@Mixin({WaterFluid.class, LavaFluid.class})
public abstract class RootFluidMixin extends FlowableFluid {
    @Inject(method = TODMixin.ON_ENTITY_COLLISION, at = @At("HEAD"), cancellable = true)
    private void onEntityCollisionOverride(World world, BlockPos pos, Entity entity, EntityCollisionHandler handler, CallbackInfo ci) {
        if(FluidBehaviourSwapper.isBehaviourSwappable(entity)) {
            FluidBehaviourSwapper.getOriginalFluidEnum(this).ifPresent((originalFluid) -> {
                originalFluid.setCancelCallingFrom();
                if(originalFluid.shouldCancelCall()) {
                    ci.cancel();
                }
                originalFluid.opposite().swapCollisionBehaviour(this, world, pos, entity, handler);
                FluidBehaviourSwapper.cleanUp();
            });
        }
    }
}
