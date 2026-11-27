package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Arrays;

@FunctionalInterface
public interface BlockBreakCallback extends Callback {
    Event<BlockBreakCallback> EVENT = EventFactory.createArrayBacked(BlockBreakCallback.class, (listeners) -> (world, player, pos, state) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.onBlockBreak(world, player, pos, state)));

    void onBlockBreak(World world, PlayerEntity player, BlockPos pos, BlockState state);
}
