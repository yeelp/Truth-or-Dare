package yeelp.truthordare.model.dares;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import yeelp.truthordare.util.DimensionVariant;
import yeelp.truthordare.util.Lib;

import java.util.Set;

public final class NetherBlockBreakerDare extends AbstractBlockBreakerDare {

    private static final Set<BlockState> CHOICES = mapBlocksToBlockState(Blocks.NETHERRACK, Blocks.BASALT, Blocks.BLACKSTONE, Blocks.NETHER_BRICKS, Blocks.MAGMA_BLOCK, Blocks.GLOWSTONE);

    @Override
    protected BlockState getRandomBlockTarget() {
        return Lib.getRandomElementFrom(CHOICES);
    }

    @Override
    public DimensionVariant getSpecificDimension() {
        return DimensionVariant.NETHER;
    }
}
