package yeelp.truthordare.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.nbt.NbtCompound;

import java.util.List;
import java.util.Map;
import java.util.Random;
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
}
