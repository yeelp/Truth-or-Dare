package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import yeelp.truthordare.event.ItemBreakCallback;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @ModifyVariable(method = "onDurabilityChange", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private Consumer<Item> onItemUse(Consumer<Item> breakCallback, @Local(argsOnly = true) int damage, @Local(argsOnly = true) @Nullable ServerPlayerEntity player) {
        ItemStack stack = (ItemStack) (Object) this;
        if(stack.isDamageable() && damage >= stack.getMaxDamage()) {
            ItemStack copy = stack.copy();
            return breakCallback.andThen((i) -> ItemBreakCallback.EVENT.invoker().accept(player, copy));
        }
        return breakCallback;
    }
}
