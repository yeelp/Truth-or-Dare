package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yeelp.truthordare.client.networking.StatusPayloadReceivers;
import yeelp.truthordare.event.EntityMoveCallback;
import yeelp.truthordare.model.truths.TwoWrongsDontMakeARightTruth;
import yeelp.truthordare.util.FluidBehaviourSwapper;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @ModifyVariable(method = "move", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private Vec3d onMove(Vec3d input,  @Local(argsOnly = true) MovementType type) {
        Entity entity = (Entity) (Object) this;
        return EntityMoveCallback.EVENT.invoker().updateMovement(entity, input, type);
    }

    @ModifyVariable(method = "updateMovementInFluid", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private TagKey<Fluid> alterUpdateMovementInFluidTag(TagKey<Fluid> tag) {
        return this.swapFluidTagIfApplicable(tag);
    }

    @ModifyArg(method = "updateSwimming", at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;isIn(Lnet/minecraft/registry/tag/TagKey;)Z"), index = 0)
    private TagKey<Fluid> alterSwimmingFluid(TagKey<Fluid> tag) {
        return this.swapFluidTagIfApplicable(tag);
    }

    @ModifyVariable(method = "getFluidHeight", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private TagKey<Fluid> AlterGetFluidHeight(TagKey<Fluid> tag) {
        return this.swapFluidTagIfApplicable(tag);
    }

    @Inject(method = "updateSubmergedInWaterState", at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;getHeight(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)F"))
    private void alterSubmergedInWaterState(CallbackInfo ci, @Local LocalRef<FluidState> state) {
        state.set(this.swapFluidStateIfApplicable(state.get()));
    }

    @SuppressWarnings("unchecked")
    @ModifyArg(method = "isInLava", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/objects/Object2DoubleMap;getDouble(Ljava/lang/Object;)D"), index = 0)
    private Object alterIsInLava(Object par1) {
        return this.swapFluidTagIfApplicable((TagKey<Fluid>) par1);
    }

    @ModifyVariable(method = "changeLookDirection", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private double alterLookDeltaX(double input) {
        if((Entity) (Object) this instanceof PlayerEntity player && StatusPayloadReceivers.isTrackedClient(TwoWrongsDontMakeARightTruth.class, player) && input > 0) {
            return 0.0;
        }
        return input;
    }

    @Unique
    private TagKey<Fluid> swapFluidTagIfApplicable(TagKey<Fluid> original) {
        Entity entity = (Entity) (Object) this;
        if(FluidBehaviourSwapper.isBehaviourSwappable(entity)) {
            return FluidBehaviourSwapper.getOriginalFluidEnum(original).opposite().getTag();
        }
        return original;
    }

    @Unique
    private FluidState swapFluidStateIfApplicable(FluidState state) {
        Entity entity = (Entity) (Object) this;
        if(FluidBehaviourSwapper.isBehaviourSwappable(entity)) {
            return FluidBehaviourSwapper.getOriginalFluidEnum(state.getFluid()).map((behaviour) -> behaviour.opposite().swapFluidState(state)).orElse(state);
        }
        return state;
    }
}
