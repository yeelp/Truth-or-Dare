package yeelp.truthordare.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import yeelp.truthordare.model.dares.IDare;
import yeelp.truthordare.model.truths.ITruth;
import yeelp.truthordare.util.Lib;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class TruthOrDareRegistry {
    private static final Map<String, TruthOrDareRegistryEntry> ENTRY_REGISTRY = Maps.newHashMap();

    private static final List<String> EFFECT_NAMES = Lists.newArrayList();
    private static final Random RNG = new Random();

    public static void register(TruthOrDareRegistryEntry entry) {
        ENTRY_REGISTRY.put(entry.getName(), entry);
        entry.registerCallbacks();
        EFFECT_NAMES.add(entry.getName());
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isTruthOrDareRegistered(String name) {
        return ENTRY_REGISTRY.containsKey(name);
    }

    public static ITruthOrDare getTruthOrDare(String name) {
        return getEntry(name).createTruthOrDare();
    }

    public static TruthOrDareRegistryEntry getEntry(String name) {
        return ENTRY_REGISTRY.get(name);
    }

    public static TruthOrDareRegistryEntry getEntry(ITruthOrDare truthOrDare) {
        return getEntry(truthOrDare.getName());
    }

    public static ITruthOrDare createTruthOrDareFromNbt(String name, NbtCompound nbt) {
        if(!isTruthOrDareRegistered(name)) {
            throw new IllegalArgumentException(name+" does not refer to an existing truth or dare!");
        }
        ITruthOrDare tod = getTruthOrDare(name);
        tod.readFromNbt(nbt);
        return tod;
    }

    public static Stream<TruthOrDareRegistryEntry> getAllTruthsAndDares() {
        return ENTRY_REGISTRY.values().stream();
    }

    public static ITruth getRandomApplicableTruth(PlayerEntity player) {
        return (ITruth) getRandomApplicableTruthOrDare(player, TruthOrDareRegistryEntry::isTruth);
    }

    public static IDare getRandomApplicableDare(PlayerEntity player) {
        return (IDare) getRandomApplicableTruthOrDare(player, TruthOrDareRegistryEntry::isDare);
    }

    private static ITruthOrDare getRandomApplicableTruthOrDare(PlayerEntity player, Predicate<TruthOrDareRegistryEntry> filter) {
        return Lib.getRandomElementFrom(getAllTruthsAndDares().filter(filter.and((entry) -> entry.applicable(player))).toList(), RNG).createTruthOrDare();
    }

    public static ITruth getRandomTruth() {
        return (ITruth) getRandomTruthOrDare(TruthOrDareRegistryEntry::isTruth);
    }

    public static IDare getRandomDare() {
        return (IDare) getRandomTruthOrDare(TruthOrDareRegistryEntry::isDare);
    }

    public static ITruthOrDare getRandomTruthOrDare() {
        return getTruthOrDare(Lib.getRandomElementFrom(EFFECT_NAMES, RNG));
    }

    private static ITruthOrDare getRandomTruthOrDare(Predicate<TruthOrDareRegistryEntry> filter) {
        return Lib.getRandomElementFrom(EFFECT_NAMES.stream().map(ENTRY_REGISTRY::get).filter(filter).toList(), RNG).createTruthOrDare();
    }
}
