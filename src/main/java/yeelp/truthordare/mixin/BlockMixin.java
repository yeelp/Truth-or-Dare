package yeelp.truthordare.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.event.BlockBreakCallback;

@Mixin(Block.class)
public abstract class BlockMixin extends AbstractBlock {

    @SuppressWarnings("unused")
    public BlockMixin(Settings settings) {
        super(settings);
    }

    @SuppressWarnings("static-method")
    @Inject(method = "onBreak", at = @At("HEAD"))
    private void onBlockBreak(World world, BlockPos pos, BlockState state, PlayerEntity player, CallbackInfoReturnable<BlockState> cir) {
        BlockBreakCallback.EVENT.invoker().onBlockBreak(world, player, pos, state);
    }
}
