package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.event.BlockInteractCallback;
import yeelp.truthordare.event.Callback.SidedCallback.Side;
import yeelp.truthordare.event.ItemUseCallbacks.Post;
import yeelp.truthordare.event.ItemUseCallbacks.Pre;

@Mixin(ServerPlayerInteractionManager.class)
public class ServerPlayerInteractionManagerMixin {

    @Inject(method = "interactItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;use(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"), cancellable = true)
    private void onItemUsePre(ServerPlayerEntity player, World world, ItemStack stack, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if(Pre.EVENT.invoker().onItemUsePre(Side.SERVER, player, world, stack, hand)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    @ModifyVariable(method = "interactItem", at = @At("STORE"), ordinal = 0)
    private ActionResult onItemUsePost(ActionResult result, @Local(argsOnly = true) ServerPlayerEntity player, @Local(argsOnly = true) World world, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) Hand hand) {
        Post.EVENT.invoker().onItemUsePost(player, world, stack, hand, result);
        return result;
    }

    @ModifyVariable(method = "interactBlock", at = @At("STORE"), ordinal = 0)
    private ActionResult onBlockStateInteract(ActionResult result, @Local(argsOnly = true) ServerPlayerEntity player, @Local BlockState state) {
        return onBlockInteract(result, player, state);
    }

    @ModifyVariable(method = "interactBlock", at = @At("STORE"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;onUse(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"), to = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;setCount(I)V")), ordinal = 0)
    private ActionResult onBlockInteractCreative(ActionResult result, @Local(argsOnly = true) ServerPlayerEntity player, @Local BlockState state) {
        return onBlockInteract(result, player, state);
    }

    @ModifyVariable(method = "interactBlock", at = @At("STORE"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;setCount(I)V"), to = @At("TAIL")), ordinal = 0)
    private ActionResult onBlockInteractSurvival(ActionResult result, @Local(argsOnly = true) ServerPlayerEntity player, @Local BlockState state) {
        return onBlockInteract(result, player, state);
    }

    @Unique
    private static ActionResult onBlockInteract(ActionResult result, ServerPlayerEntity player, BlockState state) {
        return BlockInteractCallback.EVENT.invoker().apply(result, player, state);
    }
}
