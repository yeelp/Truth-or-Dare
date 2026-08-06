package yeelp.truthordare.model;

import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.model.dares.EndBlockBreakerDare;
import yeelp.truthordare.model.dares.NetherBlockBreakerDare;
import yeelp.truthordare.model.dares.OverworldBlockBreakerDare;
import yeelp.truthordare.model.truths.HalfDamageAuraTruth;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Supplier;

@NeedsInitialization(name = TODInitialization.EFFECTS)
public final class TruthsAndDares {

    //TRUTHS
    public static final TruthOrDareRegistryEntry HALF_DAMAGE_AURA;

    //DARES
    public static final TruthOrDareRegistryEntry BLOCK_BREAKER_END;
    public static final TruthOrDareRegistryEntry BLOCK_BREAKER_NETHER;
    public static final TruthOrDareRegistryEntry BLOCK_BREAKER_OVERWORLD;

    static {
        //TRUTHS
        HALF_DAMAGE_AURA = createRegistryEntry(HalfDamageAuraTruth::new);

        //DARES
        BLOCK_BREAKER_END = createRegistryEntry(EndBlockBreakerDare::new);
        BLOCK_BREAKER_NETHER = createRegistryEntry(NetherBlockBreakerDare::new);
        BLOCK_BREAKER_OVERWORLD = createRegistryEntry(OverworldBlockBreakerDare::new);
    }

    @Initializer
    public static void registerEffects() {
        for(Field f : TruthsAndDares.class.getFields()) {
            if(Modifier.isStatic(f.getModifiers())) {
                try {
                    Object o = f.get(null);
                    if(o instanceof TruthOrDareRegistryEntry entry) {
                        if(!TruthOrDareRegistry.isTruthOrDareRegistered(entry.getName())) {
                            TruthOrDareRegistry.register(entry);
                        }
                        else {
                            throw new UnsupportedOperationException("Tried to register a truth or dare with the same name as another one! "+entry.getName());
                        }
                    }
                }
                catch(IllegalArgumentException | IllegalAccessException e) {
                    throw new RuntimeException("Unable to register Truths and Dares! Check log!", e);
                }
            }
        }
    }

    private static TruthOrDareRegistryEntry createRegistryEntry(Supplier<ITruthOrDare> generator) {
        return new TruthOrDareRegistryEntry(generator);
    }
}
