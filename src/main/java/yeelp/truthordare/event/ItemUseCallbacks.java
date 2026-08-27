package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.Arrays;

public final class ItemUseCallbacks {
    @FunctionalInterface
    public interface Pre {
        Event<Pre> EVENT = EventFactory.createArrayBacked(Pre.class, (listeners) -> (player, world, stack, hand) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.onItemUsePre(player, world, stack, hand)));

        void onItemUsePre(ServerPlayerEntity player, World world, ItemStack stack, Hand hand);
    }

    @FunctionalInterface
    public interface Post {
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
