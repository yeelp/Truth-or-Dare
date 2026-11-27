package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.model.dares.StaringContestDare;

@Mixin(EndermanEntity.class)
public abstract class EndermanEntityMixin {
    @ModifyReturnValue(method = "isPlayerStaring", at = @At("TAIL"))
    private boolean whenPlayerStaring(boolean original, PlayerEntity player) {
        if(original) {
            TODAPI.accessor.getTruthOrDare(player, StaringContestDare.class).ifPresent((dare) -> dare.stareAtCheck((EndermanEntity) (Object) this));
        }
        return original;
    }
}
