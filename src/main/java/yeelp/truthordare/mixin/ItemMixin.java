package yeelp.truthordare.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.client.networking.StatusPayloadReceivers;
import yeelp.truthordare.event.PlayerCraftedCallback;
import yeelp.truthordare.model.truths.CanYouDigItTruth;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Inject(method = "onCraftByPlayer", at = @At("HEAD"))
    private void onCraft(ItemStack stack, PlayerEntity player, CallbackInfo ci) {
        PlayerCraftedCallback.EVENT.invoker().accept(player, stack);
    }

    @Inject(method = "canMine", at = @At("HEAD"), cancellable = true)
    private void preventMine(ItemStack stack, BlockState state, World world, BlockPos pos, LivingEntity user, CallbackInfoReturnable<Boolean> cir) {
        if((user instanceof PlayerEntity player) && StatusPayloadReceivers.isTrackedClient(CanYouDigItTruth.class, player) && !stack.isIn(ItemTags.SHOVELS)) {
            cir.setReturnValue(false);
        }
    }
}
