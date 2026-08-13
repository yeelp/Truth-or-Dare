package yeelp.truthordare.model.dares;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.BlockBreakCallback;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.util.Lib;

import java.util.Optional;

public abstract class AbstractBlockBreakerDare extends AbstractDareWithCounter implements BlockBreakCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(3);
    private static final String TIME = Lib.convertTicksToTime(DURATION);
    private static final String TARGET_KEY = "target";
    private static boolean callbackRegistered = false;
    private BlockState target;

    protected AbstractBlockBreakerDare() {
        this(64);
    }

    protected AbstractBlockBreakerDare(int count) {
        super(DURATION, count);
        this.target = this.getRandomBlockTarget();
    }

    protected abstract BlockState getRandomBlockTarget();

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.target = nbt.get(TARGET_KEY, BlockState.CODEC).orElseGet(this::getRandomBlockTarget);
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        nbt.put(TARGET_KEY, BlockState.CODEC, this.target);
        return nbt;
    }

    @Override
    public void apply(PlayerEntity player) {
        //nothing
    }

    @Override
    public void registerCallbacks() {
        if(!callbackRegistered) {
            BlockBreakCallback.EVENT.register(this);
            callbackRegistered = true;
        }
    }

    @Override
    public String getDescription() {
        return "Break %d %s in %s!".formatted(this.getCountLeft(), this.target.getBlock().getName().getString(), TIME);
    }

    @Override
    public String getDisplayName() {
        return "Block Breaker";
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        //nothing
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.of("%s: %d %s left".formatted(this.getDisplayName(), this.getCountLeft(), this.target.getBlock().getName().getString()));
    }

    @Override
    public void onBlockBreak(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
        for(ITruthOrDare tod : TODAPI.accessor.getPlayerTruthOrDareEffectState(player)) {
            if(tod instanceof AbstractBlockBreakerDare dare && state.getBlock() == dare.target.getBlock() && this.areOtherChecksMet(world, player, pos, state, blockEntity, tool)) {
                dare.tickCounter();
            }
        }
    }

    protected boolean areOtherChecksMet(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
        return true;
    }
}
