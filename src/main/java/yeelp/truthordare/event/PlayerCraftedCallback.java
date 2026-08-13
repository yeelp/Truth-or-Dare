package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import yeelp.truthordare.util.TriConsumer;

import java.util.Arrays;

@FunctionalInterface
public interface PlayerCraftedCallback extends Callback, TriConsumer<PlayerEntity, Integer, ItemStack> {
    Event<PlayerCraftedCallback> EVENT = EventFactory.createArrayBacked(PlayerCraftedCallback.class, (listeners) -> (player, amount, stack) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.accept(player, amount, stack)));
}
