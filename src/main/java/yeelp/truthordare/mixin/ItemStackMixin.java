package yeelp.truthordare.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yeelp.truthordare.event.PlayerCraftedCallback;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "onCraftByPlayer", at = @At("HEAD"))
    private void onCraft(PlayerEntity player, int amount, CallbackInfo ci) {
        PlayerCraftedCallback.EVENT.invoker().accept(player, amount, (ItemStack) (Object) this);
    }
}
