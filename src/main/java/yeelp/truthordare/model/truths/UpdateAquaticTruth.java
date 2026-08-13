package yeelp.truthordare.model.truths;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import yeelp.truthordare.mixin.LivingEntityASMMixin;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

public final class UpdateAquaticTruth extends AbstractTruth {

    private static final int DURATION = Lib.convertMinutesToTicks(2);
    private static final String DESCRIPTION = "You can only breathe underwater for %s.".formatted(Lib.convertTicksToTime(DURATION));

    public UpdateAquaticTruth() {
        super(DURATION);
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        //we do the same thing done in baseTick for breathing underwater, but change the conditions.
        ServerWorld world = PlayerUtils.getServerWorldFromPlayer(player);
        if(!player.isSubmergedIn(FluidTags.WATER) || world.getBlockState(BlockPos.ofFloored(player.getX(), player.getEyeY(), player.getZ())).isOf(Blocks.BUBBLE_COLUMN)) {
            player.setAir(((LivingEntityASMMixin) player).invokeGetNextAirUnderwater(player.getAir()));
            if(player.getAir() <= -20) {
                player.setAir(0);
                world.sendEntityStatus(player, (byte) 67);
                player.damage(world, player.getDamageSources().drown(), 2.0f);
            }
        }
        else if(player.getAir() < player.getMaxAir()) {
            player.setAir(Math.min(player.getAir() + 4, player.getMaxAir()));
        }
    }

    @Override
    public String getName() {
        return "updateaquatic";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void registerCallbacks() {
        //nothing
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return player.getEntityWorld().getRegistryKey() != World.NETHER;
    }

    @Override
    public void apply(PlayerEntity player) {
        //nothing
    }

    @Override
    public void end(PlayerEntity player) {
        //nothing
    }

    @Override
    public String getDisplayName() {
        return "Update Aquatic";
    }
}
