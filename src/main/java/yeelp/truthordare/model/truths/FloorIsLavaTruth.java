package yeelp.truthordare.model.truths;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import yeelp.truthordare.util.Lib;

public final class FloorIsLavaTruth extends AbstractTruth {

    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(4, 30);
    private static final String DESC = "For %s, any block you step off of turns into lava.".formatted(Lib.convertTicksToTime(DURATION));
    private BlockPos lastPos = null;

    public FloorIsLavaTruth() {
        super(DURATION);
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        //nothing
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    @Override
    public String getDisplayName() {
        return "The Floor is Lava";
    }

    @Override
    public String getName() {
        return "floorislava";
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        BlockPos standingPos = player.supportingBlockPos.orElse(null);
        if(this.lastPos != null && !this.lastPos.equals(standingPos)) {
            player.getEntityWorld().setBlockState(this.lastPos, Blocks.LAVA.getDefaultState());
        }
        this.lastPos = player.isOnGround() ? standingPos : null;
    }
}
