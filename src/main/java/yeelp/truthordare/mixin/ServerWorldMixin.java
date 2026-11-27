package yeelp.truthordare.mixin;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yeelp.truthordare.event.WorldTickCallback;
import yeelp.truthordare.model.truths.TradeOffTruth;

import java.util.function.BooleanSupplier;

@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void onWorldTick(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        //TODO is this actually used?
        WorldTickCallback.EVENT.invoker().accept((ServerWorld) (Object) this);
    }

    @Inject(method = "setBlockBreakingInfo", at = @At("HEAD"))
    private void onSetBlockBreaking(int entityId, BlockPos pos, int progress, CallbackInfo ci) {
        TradeOffTruth.processBlockBreaking(entityId, (ServerWorld) (Object) this, pos);
    }
}
