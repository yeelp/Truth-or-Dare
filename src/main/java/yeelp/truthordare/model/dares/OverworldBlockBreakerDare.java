package yeelp.truthordare.model.dares;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import yeelp.truthordare.util.Lib;

import java.util.Set;

public final class OverworldBlockBreakerDare extends AbstractBlockBreakerDare {

    private static final Set<BlockState> CHOICES = mapBlocksToBlockState(Blocks.STONE, Blocks.COBBLESTONE, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE, Blocks.DIRT, Blocks.SAND, Blocks.GRAVEL, Blocks.TUFF);

    @Override
    protected BlockState getRandomBlockTarget() {
        return Lib.getRandomElementFrom(CHOICES);
    }


    @Override
    public String getName() {
        return "blockbreakeroverworld";
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return player.getEntityWorld().getRegistryKey() == World.OVERWORLD;
    }
}
