package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.event.ItemUseCallbacks.Post;
import yeelp.truthordare.event.ItemUseCallbacks.Pre;

@Mixin(ServerPlayerInteractionManager.class)
public class ServerPlayerInteractionManagerMixin {

    @Inject(method = "interactItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;use(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"))
    private void onItemUsePre(ServerPlayerEntity player, World world, ItemStack stack, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        Pre.EVENT.invoker().onItemUsePre(player, world, stack, hand);
    }

    @ModifyVariable(method = "interactItem", at = @At("STORE"), ordinal = 0)
    private ActionResult onItemUsePost(ActionResult result, @Local(argsOnly = true) ServerPlayerEntity player, @Local(argsOnly = true) World world, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) Hand hand) {
        Post.EVENT.invoker().onItemUsePost(player, world, stack, hand, result);
        return result;
    }
}
