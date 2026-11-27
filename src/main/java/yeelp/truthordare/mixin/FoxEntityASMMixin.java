package yeelp.truthordare.mixin;

import net.minecraft.entity.passive.FoxEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FoxEntity.class)
public interface FoxEntityASMMixin {
    @Invoker("setAggressive")
    void invokeSetAggressive(boolean aggressive);

    @Invoker("setChasing")
    void invokeSetChasing(boolean chasing);

    @Invoker("setCrouching")
    void invokeSetCrouching(boolean crouching);

    @Invoker("setSitting")
    void invokeSetSitting(boolean sitting);

    @Invoker("setRollingHead")
    void invokeSetRollingHead(boolean rolling);

    @Invoker("setSleeping")
    void invokeSetSleeping(boolean sleeping);

    @Invoker("setWalking")
    void invokeSetWalking(boolean walking);
}
