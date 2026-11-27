package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.collection.WeightedPool;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SpawnSettings.SpawnEntry;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import yeelp.truthordare.model.truths.NoRestrictionsTruth;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    @ModifyReturnValue(method = "getEntitySpawnList", at = @At("RETURN"))
    private WeightedPool<SpawnEntry> alterEntitySpawnList(WeightedPool<SpawnEntry> original, RegistryEntry<Biome> biome, StructureAccessor accessor, SpawnGroup group, BlockPos pos) {
        return NoRestrictionsTruth.getCombinedSpawnPool(((StructureAccessorASMMixin) accessor).getWorld(), biome, accessor.getRegistryManager(), original, group, pos);
    }
}
