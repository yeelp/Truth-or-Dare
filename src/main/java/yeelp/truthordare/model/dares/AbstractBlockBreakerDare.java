package yeelp.truthordare.model.dares;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.BlockBreakCallback;
import yeelp.truthordare.event.Callback;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.util.IDimensionVariable;
import yeelp.truthordare.util.Lib;

import java.util.Optional;
import java.util.Set;

public abstract class AbstractBlockBreakerDare extends AbstractDareWithCounter implements BlockBreakCallback, IDimensionVariable {

    private static final int DURATION = Lib.convertMinutesToTicks(3);
    private static final String TARGET_KEY = "target";
    private static boolean callbackRegistered = false;
    private static final String DISPLAY_NAME = "Block Breaker",
            DESC_TEMPLATE = "Break %%d %%s in %s!".formatted(Lib.convertTicksToTime(DURATION)),
            DISPLAY_TEMPLATE = "%s: %%d %%s left".formatted(DISPLAY_NAME);

    private BlockState target;

    protected AbstractBlockBreakerDare() {
        this(64);
    }

    protected AbstractBlockBreakerDare(int duration, int count) {
        super(duration, count);
        this.target = this.getRandomBlockTarget();
    }

    protected AbstractBlockBreakerDare(int count) {
        this(DURATION, count);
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
    public void registerCallbacks() {
        if(!callbackRegistered) {
            BlockBreakCallback.EVENT.register(this);
            callbackRegistered = true;
        }
    }

    @Override
    public String getDescription() {
        return DESC_TEMPLATE.formatted(this.getCountLeft(), this.target.getBlock().getName().getString());
    }

    @Override
    public String getName() {
        return this.getSpecificDimension().addNameSuffix("blockbreaker");
    }

    @Override
    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    protected String getSuperDisplayName() {
        return super.getDisplayName();
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return this.getSpecificDimension().isInDimension(player);
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.of(DISPLAY_TEMPLATE.formatted(this.getCountLeft(), this.target.getBlock().getName().getString()));
    }

    @Override
    public final void onBlockBreak(World world, PlayerEntity player, BlockPos pos, BlockState state) {
        if(Callback.isNonPlayerOrClientSided(player)) {
            return;
        }
        for(ITruthOrDare tod : TODAPI.accessor.getPlayerTruthOrDareEffectState(player)) {
            if(tod instanceof AbstractBlockBreakerDare dare && state.getBlock() == dare.target.getBlock() && dare.areOtherChecksMet(world, player, pos, state)) {
                dare.tickCounter();
            }
        }
    }

    protected boolean areOtherChecksMet(World world, PlayerEntity player, BlockPos pos, BlockState state) {
        return true;
    }

    protected static Set<BlockState> mapBlocksToBlockState(Block... blocks) {
        return Lib.collectToSet(Block::getDefaultState, blocks);
    }
}
