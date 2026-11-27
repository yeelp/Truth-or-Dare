package yeelp.truthordare.model.dares;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import yeelp.truthordare.util.DimensionVariant;
import yeelp.truthordare.util.Lib;

import java.util.Set;

public final class EndBlockBreakerDare extends AbstractBlockBreakerDare {

    private static final Set<BlockState> CHOICES = mapBlocksToBlockState(Blocks.END_STONE, Blocks.OBSIDIAN);
    private static final int OBSIDIAN_BREAK_COUNT = 6;

    @Override
    protected BlockState getRandomBlockTarget() {
        BlockState state = Lib.getRandomElementFrom(CHOICES);
        if(state.getBlock() == Blocks.OBSIDIAN) {
            this.setCountLeft(OBSIDIAN_BREAK_COUNT);
        }
        return state;
    }

    @Override
    public DimensionVariant getSpecificDimension() {
        return DimensionVariant.END;
    }
}
