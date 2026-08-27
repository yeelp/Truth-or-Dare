package yeelp.truthordare.model;

import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.model.dares.*;
import yeelp.truthordare.model.truths.HalfDamageAuraTruth;
import yeelp.truthordare.model.truths.MobDuplicatorTruth;
import yeelp.truthordare.model.truths.UpdateAquaticTruth;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Supplier;

@NeedsInitialization(name = TODInitialization.EFFECTS)
public final class TruthsAndDares {

    //TRUTHS
    public static final TruthOrDareRegistryEntry HALF_DAMAGE_AURA;
    public static final TruthOrDareRegistryEntry MOB_DUPLICATOR;
    public static final TruthOrDareRegistryEntry UPDATE_AQUATIC;

    //DARES
    public static final TruthOrDareRegistryEntry ANKLE_BREAKER;
    public static final TruthOrDareRegistryEntry ARMOR_UP;
    public static final TruthOrDareRegistryEntry BAKER;
    public static final TruthOrDareRegistryEntry BAT_KILLER;
    public static final TruthOrDareRegistryEntry BEEFOULING;
    public static final TruthOrDareRegistryEntry BLOCK_BREAKER_END;
    public static final TruthOrDareRegistryEntry BLOCK_BREAKER_NETHER;
    public static final TruthOrDareRegistryEntry BLOCK_BREAKER_OVERWORLD;
    public static final TruthOrDareRegistryEntry DRAGON_MINT;
    public static final TruthOrDareRegistryEntry EMPTY_HANDED;
    public static final TruthOrDareRegistryEntry ENVIRONMENTALIST;
    public static final TruthOrDareRegistryEntry EYE_FOR_EYE;
    public static final TruthOrDareRegistryEntry PACIFIST;
    public static final TruthOrDareRegistryEntry PRISON_WARDEN;
    public static final TruthOrDareRegistryEntry TOTALLY_SAFE_SOUP;
    public static final TruthOrDareRegistryEntry UNTOUCHABLE;

    static {
        //TRUTHS
        HALF_DAMAGE_AURA = createRegistryEntry(HalfDamageAuraTruth::new);
        MOB_DUPLICATOR = createRegistryEntry(MobDuplicatorTruth::new);
        UPDATE_AQUATIC = createRegistryEntry(UpdateAquaticTruth::new);
        //DARES
        ANKLE_BREAKER = createRegistryEntry(AnkleBreakerDare::new);
        ARMOR_UP = createRegistryEntry(ArmorUpDare::new);
        BAKER = createRegistryEntry(BakerDare::new);
        BAT_KILLER = createRegistryEntry(BatKillerDare::new);
        BEEFOULING = createRegistryEntry(BeefoulingDare::new);
        BLOCK_BREAKER_END = createRegistryEntry(EndBlockBreakerDare::new);
        BLOCK_BREAKER_NETHER = createRegistryEntry(NetherBlockBreakerDare::new);
        BLOCK_BREAKER_OVERWORLD = createRegistryEntry(OverworldBlockBreakerDare::new);
        DRAGON_MINT = createRegistryEntry(DragonMintDare::new);
        EMPTY_HANDED = createRegistryEntry(EmptyHandedDare::new);
        ENVIRONMENTALIST = createRegistryEntry(EnvironmentalistDare::new);
        EYE_FOR_EYE = createRegistryEntry(EyeForEyeDare::new);
        PACIFIST = createRegistryEntry(PacifistDare::new);
        PRISON_WARDEN = createRegistryEntry(PrisonWardenDare::new);
        TOTALLY_SAFE_SOUP = createRegistryEntry(TotallySafeSoupDare::new);
        UNTOUCHABLE = createRegistryEntry(UntouchableDare::new);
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
