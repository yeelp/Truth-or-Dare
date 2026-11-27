package yeelp.truthordare.model.truths;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.collection.WeightedPool;
import net.minecraft.util.collection.WeightedPool.Builder;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.*;
import net.minecraft.world.SpawnHelper.Checker;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.biome.SpawnSettings.SpawnEntry;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.EntitySpawnCallbacks.EntitySpawnCallback;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public final class NoRestrictionsTruth extends AbstractTruthAura implements EntitySpawnCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(4), RADIUS = 32;
    private static final String DESC = "For %s, mobs can spawn around you without restrictions.".formatted(Lib.convertTicksToTime(DURATION));
    private static final Map<RegistryKey<World>, Map<SpawnGroup, WeightedPool<SpawnEntry>>> COMBINED_SPAWN_POOL = Maps.newHashMap();

    public NoRestrictionsTruth() {
        super(DURATION, RADIUS);
    }

    @Override
    public String getName() {
        return "norestrictions";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        EntitySpawnCallback.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return !PlayerUtils.isPlayerInDimension(player, World.END);
    }

    @Override
    public String getDisplayName() {
        return "No Restrictions";
    }

    @Override
    public boolean shouldForceEntitySpawn(EntityType<?> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos) {
        return isAffectedPlayerNearby(world, this.getAura(pos));
    }

    @Override
    public boolean isSpawnPosAllowed(EntityType<?> type, WorldView world, BlockPos pos) {
        if(world instanceof EntityView view) {
            return isAffectedPlayerNearby(view, this.getAura(pos));
        }
        return false;
    }

    @Override
    public boolean isSpawnConditionAllowed(ServerWorld world, MobEntity mob) {
        return isAffectedPlayerNearby(world, this.getAura(mob.getBlockPos()));
    }

    private static boolean isAffectedPlayerNearby(EntityView view, Box box) {
        return !view.getEntitiesByClass(PlayerEntity.class, box, (player) -> TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.NO_RESTRICTIONS)).isEmpty();
    }

    public static WeightedPool<SpawnEntry> getCombinedSpawnPool(WorldAccess world, RegistryEntry<Biome> biome, DynamicRegistryManager registry, WeightedPool<SpawnSettings.SpawnEntry> existingEntries, SpawnGroup group, BlockPos pos) {
        if(!isAffectedPlayerNearby(world, getBoxStaticallyUsingRadius(pos))) {
            return existingEntries;
        }
        RegistryKey<World> dimension;
        if(biome.isIn(BiomeTags.IS_NETHER)) {
            dimension = World.NETHER;
        }
        else if(biome.isIn(BiomeTags.IS_END)) {
            return existingEntries;
        }
        else {
            dimension = World.OVERWORLD;
        }
        Map<SpawnGroup, WeightedPool<SpawnEntry>> combinedPool = COMBINED_SPAWN_POOL.computeIfAbsent(dimension, (w) -> new EnumMap<>(SpawnGroup.class));
        if(!combinedPool.containsKey(group)) {
            Builder<SpawnEntry> builder = new Builder<>();
            registry.getOrThrow(RegistryKeys.BIOME).streamEntries().filter((b) -> b.isIn(dimension == World.OVERWORLD ? BiomeTags.IS_OVERWORLD : BiomeTags.IS_NETHER)).forEach((b) -> b.value().getSpawnSettings().getSpawnEntries(group).getEntries().forEach((weighted) -> builder.add(weighted.value(), weighted.weight())));
            combinedPool.put(group, builder.build());
        }
        Builder<SpawnEntry> builder = new Builder<>();
        Set<EntityType<?>> usedTypes = Sets.newHashSet();
        Stream.concat(existingEntries.getEntries().stream(), combinedPool.get(group).getEntries().stream()).forEach((weighted) -> {
            EntityType<?> type = weighted.value().type();
            if(!usedTypes.contains(type)) {
                usedTypes.add(type);
                builder.add(weighted.value(), weighted.weight());
            }
        });
        return builder.build();
    }

    public static Checker getOverrideChecker(Checker checker, ServerWorld world, BlockPos pos) {
        if(!isAffectedPlayerNearby(world, getBoxStaticallyUsingRadius(pos))) {
            return checker;
        }
        return (type, position, chunk) -> isAffectedPlayerNearby(world, getBoxStaticallyUsingRadius(position));
    }

    private static Box getBoxStaticallyUsingRadius(BlockPos pos) {
        return Box.from(BlockBox.create(pos.east(RADIUS).north(RADIUS).up(RADIUS), pos.west(RADIUS).south(RADIUS).down(RADIUS)));
    }
}
