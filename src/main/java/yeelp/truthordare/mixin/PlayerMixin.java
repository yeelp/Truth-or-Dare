package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yeelp.truthordare.event.PlayerDamageCallback;
import yeelp.truthordare.event.PlayerTickCallback;

@Mixin(PlayerEntity.class)
public abstract class PlayerMixin {

    @Inject(at = @At("HEAD"), method = "tick")
    private void tick(@SuppressWarnings("unused") CallbackInfo ci) {
        PlayerTickCallback.EVENT.invoker().accept((PlayerEntity) (Object) this);
    }

    @ModifyVariable(method = "applyDamage", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float onDamage(float amount, @Local(argsOnly = true) DamageSource source) {
        PlayerEntity entity = (PlayerEntity) (Object) this;
        return PlayerDamageCallback.EVENT.invoker().apply(entity, source, amount);
    }
}
