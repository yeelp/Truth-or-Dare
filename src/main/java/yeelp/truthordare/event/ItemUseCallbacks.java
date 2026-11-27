package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import yeelp.truthordare.event.Callback.SidedCallback;

import java.util.Arrays;

public final class ItemUseCallbacks {
    @FunctionalInterface
    public interface Pre extends SidedCallback {
        Event<Pre> EVENT = EventFactory.createArrayBacked(Pre.class, (listeners) -> (side, player, world, stack, hand) -> Arrays.stream(listeners).sorted().reduce(false, (b, callback) -> b || callback.onItemUsePre(side, player, world, stack, hand), Boolean::logicalOr));

        boolean onItemUsePre(Side side, PlayerEntity player, World world, ItemStack stack, Hand hand);
    }

    @FunctionalInterface
    public interface Post extends Callback {
        Event<Post> EVENT = EventFactory.createArrayBacked(Post.class, (listeners) -> (player, world, stack, hand, result) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.onItemUsePost(player, world, stack, hand, result)));

        void onItemUsePost(ServerPlayerEntity player, World world, ItemStack stack, Hand hand, ActionResult result);
    }

    public interface ItemUseCallback extends Pre, Post {
        static void register(ItemUseCallback callback) {
            Pre.EVENT.register(callback);
            Post.EVENT.register(callback);
        }
    }
}
