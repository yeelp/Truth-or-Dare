package yeelp.truthordare.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.function.BiConsumer;

public interface LivingEntityUseItemCallback extends Callback, BiConsumer<LivingEntity, ItemStack> {
    Event<LivingEntityUseItemCallback> EVENT = EventFactory.createArrayBacked(LivingEntityUseItemCallback.class, (listeners) -> (entity, stack) -> Arrays.stream(listeners).sorted().forEach((callback) -> callback.accept(entity, stack)));
}
