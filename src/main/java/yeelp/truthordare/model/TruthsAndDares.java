package yeelp.truthordare.model;

import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Supplier;

@NeedsInitialization(name = TODInitialization.EFFECTS)
public final class TruthsAndDares {

    static {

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
