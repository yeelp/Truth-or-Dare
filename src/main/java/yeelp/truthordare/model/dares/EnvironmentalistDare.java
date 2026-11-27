package yeelp.truthordare.model.dares;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.BlockBreakCallback;
import yeelp.truthordare.event.Callback;
import yeelp.truthordare.util.Lib;

import java.util.Optional;

public final class EnvironmentalistDare extends AbstractFailableDare implements BlockBreakCallback {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(2, 30);
    private static final String DESC = "Don't break any blocks for %s.".formatted(Lib.convertTicksToTime(DURATION));

    public EnvironmentalistDare() {
        super(DURATION);
    }

    @Override
    public void onBlockBreak(World world, PlayerEntity player, BlockPos pos, BlockState state) {
        if(Callback.isNonPlayerOrClientSided(player)) {
            return;
        }
        TODAPI.accessor.getTruthOrDare(player, EnvironmentalistDare.class).ifPresent(AbstractFailableDare::markFailed);
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "environmentalist";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        BlockBreakCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

}
