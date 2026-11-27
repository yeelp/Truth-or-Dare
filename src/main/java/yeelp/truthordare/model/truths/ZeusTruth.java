package yeelp.truthordare.model.truths;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

public final class ZeusTruth extends AbstractIntervalTruth {
    private static final int DURATION = Lib.convertMinutesToTicks(3), INTERVAL = Lib.convertSecondsToTicks(5);
    private static final String DESC = "For the next %s, lightning strikes you every %s when exposed to the sky.".formatted(Lib.convertTicksToTime(DURATION), Lib.convertTicksToTime(INTERVAL));

    public ZeusTruth() {
        super(DURATION, INTERVAL);
    }

    @Override
    public String getName() {
        return "zeus";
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
        return !PlayerUtils.isPlayerInDimension(player, World.NETHER);
    }

    @Override
    public void apply(PlayerEntity player) {
        World world = player.getEntityWorld();
        BlockPos pos = player.getBlockPos();
        if(world.getRegistryKey() == World.END ? world.isSkyVisible(pos) : isExposedToSkyAllowingFluids(world, pos)) {
            LightningEntity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
            lightning.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), 0.0f, 0.0f);
            world.spawnEntity(lightning);
        }
    }

    @SuppressWarnings("deprecation")
    private boolean isExposedToSkyAllowingFluids(World world, BlockPos pos) {
        if(world.isSkyVisible(pos)) {
            return true;
        }
        for(; pos.getY() < world.getHeight(); pos = pos.up()) {
            BlockState state = world.getBlockState(pos);
            if(state.getOpacity() > 0 && !state.isLiquid()) {
                return false;
            }
        }
        return world.isSkyVisible(pos);
    }
}
