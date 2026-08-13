package yeelp.truthordare.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityASMMixin {

    @Invoker("getNextAirUnderwater")
    int invokeGetNextAirUnderwater(int air);
}
