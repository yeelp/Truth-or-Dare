package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import yeelp.truthordare.util.TriFunction;

import java.util.Arrays;
import java.util.Iterator;

public interface BlockInteractCallback extends Callback, TriFunction<ActionResult, PlayerEntity, BlockState, ActionResult> {
    Event<BlockInteractCallback> EVENT = EventFactory.createArrayBacked(BlockInteractCallback.class, (listeners) -> (result, player, state) -> {
        Iterator<BlockInteractCallback> callbacks = Arrays.stream(listeners).sorted().iterator();
        ActionResult ar = result;
        //noinspection StatementWithEmptyBody
        for(; callbacks.hasNext(); ar = callbacks.next().apply(ar, player, state));
        return ar;
    });
}
