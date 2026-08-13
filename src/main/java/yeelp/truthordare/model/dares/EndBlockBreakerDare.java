package yeelp.truthordare.model.dares;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

import java.util.List;
import java.util.stream.Stream;

public final class EndBlockBreakerDare extends AbstractBlockBreakerDare {

    private static final List<BlockState> CHOICES = Stream.of(Blocks.END_STONE, Blocks.OBSIDIAN).map(Block::getDefaultState).toList();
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
    public String getName() {
        return "blockbreakerend";
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, World.END);
    }
}
