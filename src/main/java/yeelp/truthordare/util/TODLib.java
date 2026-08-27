package yeelp.truthordare.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;

import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

public final class TODLib {

    /**
     * Create a filter that returns true if a player is in certain biomes.
     *
     * @param allowedBiomes The biomes that are allowed
     * @return A predicate that returns true if the specified player is in one of the allowed biomes.
     */
    @SafeVarargs
    public static Predicate<PlayerEntity> createBiomeFilter(RegistryKey<Biome>... allowedBiomes) {
        Set<RegistryKey<Biome>> biomes = Lib.collectToSet(Function.identity(), allowedBiomes);
        return (player) -> player.getEntityWorld().getBiome(player.getBlockPos()).getKey().filter(biomes::contains).isPresent();
    }
}
