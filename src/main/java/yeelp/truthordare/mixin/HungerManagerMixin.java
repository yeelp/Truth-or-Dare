package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.HungerConstants;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.model.truths.SimochiTruth;

@Mixin(HungerManager.class)
public abstract class HungerManagerMixin {
    @Shadow
    private int foodLevel;

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"), index = 0)
    private float alterSaturationChange(float saturation, @Local(argsOnly = true) ServerPlayerEntity player) {
        return alterHungerSatDecrease(saturation, this.foodLevel, player);
    }

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I"), index = 0)
    private int alterHungerChange(int hunger, @Local(argsOnly = true) ServerPlayerEntity player) {
        return (int) alterHungerSatDecrease(hunger, HungerConstants.FULL_FOOD_LEVEL, player);
    }

    @ModifyVariable(method = "addInternal", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int alterHungerGain(int original) {
        return (int) SimochiTruth.processHungerSatGain((HungerManager) (Object) this, original);
    }

    @ModifyVariable(method = "addInternal", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float alterSaturationGain(float original) {
        return SimochiTruth.processHungerSatGain((HungerManager) (Object) this, original);
    }

    @Definition(id = "saturationLevel", field = "Lnet/minecraft/entity/player/HungerManager;saturationLevel:F")
    @Expression("this.saturationLevel > 0.0")
    @WrapOperation(method = "update", at = @At("MIXINEXTRAS:EXPRESSION"), slice = @Slice(from = @At("HEAD"), to = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerWorld;getGameRules()Lnet/minecraft/world/rule/GameRules;")))
    private boolean allowSaturationGain(float left, float right, Operation<Boolean> original) {
        return SimochiTruth.allowSaturationGain((HungerManager) (Object) this) || original.call(left, right);
    }

    @Unique
    private static float alterHungerSatDecrease(float value, float max, ServerPlayerEntity player) {
        //+2 to increase as the passed value was already decreased by 1; we need to undo that decrease
        return TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.SIMOCHI) ? Math.min(value + 2, max) : value;
    }
}
