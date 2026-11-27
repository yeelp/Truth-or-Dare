package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.function.BiConsumer;

@FunctionalInterface
public interface ItemBreakCallback extends BiConsumer<PlayerEntity, ItemStack> {
    Event<ItemBreakCallback> EVENT = EventFactory.createArrayBacked(ItemBreakCallback.class, (listeners) -> (player, stack) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.accept(player, stack)));
}
