package yeelp.truthordare.model.dares;

import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeKeys;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.TODLib;

import java.util.Optional;
import java.util.function.Predicate;

public final class StaringContestDare extends AbstractDareWithCounter {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(2, 30),
            COUNT_MIN = 4,
            COUNT_MAX = 6;
    private static final String DISPLAY_NAME = "Staring Contest",
            DESC_TEMPLATE = "Look at %%d Endermen to provoke them within %s!".formatted(Lib.convertTicksToTime(DURATION)),
            DISPLAY_TEMPLATE = "%s: %%d Endermen left".formatted(DISPLAY_NAME);
    private static final Predicate<PlayerEntity> BIOME_FILTER_NETHER_ONLY = TODLib.createBiomeFilter(BiomeKeys.WARPED_FOREST);

    public StaringContestDare() {
        super(DURATION, Lib.getRNG().nextInt(COUNT_MIN, COUNT_MAX));
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.of(DISPLAY_TEMPLATE.formatted(this.getCountLeft()));
    }

    @Override
    public String getName() {
        return "staringcontest";
    }

    @Override
    public String getDescription() {
        return DESC_TEMPLATE.formatted(this.getCountLeft());
    }

    @Override
    public void registerCallbacks() {
        //nothing
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, World.END) || BIOME_FILTER_NETHER_ONLY.test(player);
    }

    @Override
    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    public void stareAtCheck(EndermanEntity enderman) {
        if(enderman.isProvoked() || enderman.isAngry()) {
            return;
        }
        this.tickCounter();
    }
}
