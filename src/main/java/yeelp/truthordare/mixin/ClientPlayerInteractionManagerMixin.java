package yeelp.truthordare.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.client.networking.StatusPayloadReceivers;
import yeelp.truthordare.event.Callback.SidedCallback.Side;
import yeelp.truthordare.event.ItemUseCallbacks.Pre;
import yeelp.truthordare.model.truths.CanYouDigItTruth;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {

    @Inject(method = "interactItem", at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/mutable/MutableObject;<init>()V"), cancellable = true)
    private void onInteractItem(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if(Pre.EVENT.invoker().onItemUsePre(Side.CLIENT, player, player.getEntityWorld(), player.getStackInHand(hand), hand)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
    @Inject(method = "interactBlock", at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/mutable/MutableObject;<init>()V"), cancellable = true)
    private void onBlockInteract(ClientPlayerEntity player, Hand hand, BlockHitResult result, CallbackInfoReturnable<ActionResult> cir) {
        if(player.getEntityWorld().getBlockState(result.getBlockPos()).getBlock() == Blocks.CRAFTING_TABLE) {
            return;
        }
        ItemStack stack = player.getStackInHand(hand);
        if(StatusPayloadReceivers.isTrackedClient(CanYouDigItTruth.class, player) && !(stack.isIn(ItemTags.SHOVELS) || stack.getItem() == Items.CRAFTING_TABLE)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}
