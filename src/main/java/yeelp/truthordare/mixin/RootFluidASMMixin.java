package yeelp.truthordare.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCollisionHandler;
import net.minecraft.fluid.LavaFluid;
import net.minecraft.fluid.WaterFluid;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import yeelp.truthordare.ModConsts.TODMixin;

@Mixin({WaterFluid.class, LavaFluid.class})
public interface RootFluidASMMixin {
    @Invoker(TODMixin.ON_ENTITY_COLLISION)
    void invokeOnEntityCollision(World world, BlockPos pos, Entity entity, EntityCollisionHandler handler);
}
