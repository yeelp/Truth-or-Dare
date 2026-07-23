package yeelp.truthordare.mixin;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yeelp.truthordare.event.PlayerTickCallback;

@Mixin(PlayerEntity.class)
public abstract class PlayerMixin {

    @Inject(at = @At("HEAD"), method = "tick")
    private void tick(@SuppressWarnings("unused") CallbackInfo ci) {
        PlayerTickCallback.EVENT.invoker().accept((PlayerEntity) (Object) this);
    }
}
