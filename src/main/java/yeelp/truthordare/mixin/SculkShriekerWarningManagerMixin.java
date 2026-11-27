package yeelp.truthordare.mixin;

import net.minecraft.block.entity.SculkShriekerWarningManager;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.model.dares.PrisonWardenDare;

@Mixin(SculkShriekerWarningManager.class)
public abstract class SculkShriekerWarningManagerMixin {

    @Inject(method = "setWarningLevel", at = @At("HEAD"))
    private void onIncrement(int newLevel, CallbackInfo ci) {
        if(newLevel < 4) {
            return;
        }
        PrisonWardenDare.getListeners().forEach((listener) -> {
            PlayerEntity player = listener.getPlayer();
            player.getSculkShriekerWarningManager().ifPresent((manager) -> {
                SculkShriekerWarningManager thisManager = (SculkShriekerWarningManager) (Object) this;
                if(thisManager.equals(manager)) {
                    TODAPI.accessor.getTruthOrDare(player, PrisonWardenDare.class).ifPresent(PrisonWardenDare::markCompleted);
                }
            });
        });
    }
}
