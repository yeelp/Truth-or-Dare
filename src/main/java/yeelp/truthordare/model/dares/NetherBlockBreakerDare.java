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

public final class NetherBlockBreakerDare extends AbstractBlockBreakerDare {

    private static final List<BlockState> CHOICES = Stream.of(Blocks.NETHERRACK, Blocks.BASALT, Blocks.BLACKSTONE, Blocks.NETHER_BRICKS, Blocks.MAGMA_BLOCK, Blocks.GLOWSTONE).map(Block::getDefaultState).toList();

    @Override
    protected BlockState getRandomBlockTarget() {
        return Lib.getRandomElementFrom(CHOICES);
    }

    @Override
    public String getName() {
        return "blockbreakernether";
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, World.NETHER);
    }
}
