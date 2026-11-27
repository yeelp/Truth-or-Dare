package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.function.BiConsumer;

@FunctionalInterface
public interface PlayerCraftedCallback extends Callback, BiConsumer<PlayerEntity, ItemStack> {
    Event<PlayerCraftedCallback> EVENT = EventFactory.createArrayBacked(PlayerCraftedCallback.class, (listeners) -> (player, stack) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.accept(player, stack)));
}
