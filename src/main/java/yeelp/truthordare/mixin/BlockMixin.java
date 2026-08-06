package yeelp.truthordare.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yeelp.truthordare.event.BlockBreakCallback;

@Mixin(Block.class)
public abstract class BlockMixin extends AbstractBlock {

    @SuppressWarnings("unused")
    public BlockMixin(Settings settings) {
        super(settings);
    }

    @SuppressWarnings("static-method")
    @Inject(method = "afterBreak", at = @At("HEAD"))
    private void onBlockBreak(World world, PlayerEntity player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, CallbackInfo ci) {
        BlockBreakCallback.EVENT.invoker().onBlockBreak(world, player, pos, state, blockEntity, tool);
    }
}
