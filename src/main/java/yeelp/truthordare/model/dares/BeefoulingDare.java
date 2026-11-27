package yeelp.truthordare.model.dares;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BeehiveBlockEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeKeys;
import yeelp.truthordare.util.DimensionVariant;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.TODLib;

import java.util.Optional;
import java.util.function.Predicate;

public final class BeefoulingDare extends AbstractBlockBreakerDare {
    private static final int DURATION = Lib.convertMinutesToTicks(5);
    private static final String DESC = "Break a Bee Nest and provoke the Bees inside in %s!".formatted(Lib.convertTicksToTime(DURATION));
    private static final Predicate<PlayerEntity> BIOME_FILTER = TODLib.createBiomeFilter(BiomeKeys.MEADOW, BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.CHERRY_GROVE, BiomeKeys.MANGROVE_SWAMP, BiomeKeys.FLOWER_FOREST, BiomeKeys.BIRCH_FOREST, BiomeKeys.FOREST, BiomeKeys.OLD_GROWTH_BIRCH_FOREST, BiomeKeys.BIRCH_FOREST);

    public BeefoulingDare() {
        super(DURATION, 1);
    }

    @Override
    protected BlockState getRandomBlockTarget() {
        return Blocks.BEE_NEST.getDefaultState();
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public String getDisplayName() {
        return super.getSuperDisplayName();
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    protected boolean areOtherChecksMet(World world, PlayerEntity player, BlockPos pos, BlockState state) {
        ItemStack tool = player.getMainHandStack();
        if(EnchantmentHelper.getLevel(player.getRegistryManager().getEntryOrThrow(Enchantments.SILK_TOUCH), tool) > 0) {
            return false;
        }
        if(world.getBlockEntity(pos) instanceof BeehiveBlockEntity hive) {
            return !hive.hasNoBees();
        }
        return false;
    }

    @Override
    public String getName() {
        return "beefouling";
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return super.applicable(player) && player.getY() >= PlayerUtils.getServerWorldFromPlayer(player).getChunkManager().getChunkGenerator().getSeaLevel() && BIOME_FILTER.test(player);
    }

    @Override
    public DimensionVariant getSpecificDimension() {
        return DimensionVariant.OVERWORLD;
    }
}
