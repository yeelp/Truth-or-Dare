package yeelp.truthordare.mixin;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.vehicle.VehicleEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.model.truths.MobTransmutationTruth;

@Mixin(VehicleEntity.class)
public abstract class VehicleEntityMixin {
    @Inject(method = "damage", at = @At("HEAD"))
    private void onDamage(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        MobTransmutationTruth.onVehicleHit((VehicleEntity) (Object) this, source, amount);
    }
}
