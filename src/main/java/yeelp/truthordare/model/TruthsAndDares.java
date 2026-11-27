package yeelp.truthordare.model;

import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.model.dares.*;
import yeelp.truthordare.model.truths.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Supplier;

@NeedsInitialization(name = TODInitialization.EFFECTS)
public final class TruthsAndDares {

    //TRUTHS
    //TODO: 30 Truths total
    public static final TruthOrDareRegistryEntry ARACHNOPHOBIA;
    public static final TruthOrDareRegistryEntry BLOATED;
    public static final TruthOrDareRegistryEntry CAN_YOU_DIG_IT;
    public static final TruthOrDareRegistryEntry FLOOR_IS_LAVA;
    public static final TruthOrDareRegistryEntry FLUID_FAKE_OUT;
    public static final TruthOrDareRegistryEntry GROUNDED;
    public static final TruthOrDareRegistryEntry HALF_DAMAGE_AURA;
    public static final TruthOrDareRegistryEntry MINI_ME;
    public static final TruthOrDareRegistryEntry MOB_DUPLICATOR;
    public static final TruthOrDareRegistryEntry MOB_TRANSMUTATION;
    public static final TruthOrDareRegistryEntry NO_RESTRICTIONS;
    public static final TruthOrDareRegistryEntry SIMOCHI;
    public static final TruthOrDareRegistryEntry SNIPER;
    public static final TruthOrDareRegistryEntry STAR_OF_THE_SHOW;
    public static final TruthOrDareRegistryEntry TRADE_OFF;
    public static final TruthOrDareRegistryEntry TWO_WRONGS_NO_RIGHT;
    public static final TruthOrDareRegistryEntry UPDATE_AQUATIC;
    public static final TruthOrDareRegistryEntry ZERO_G;
    public static final TruthOrDareRegistryEntry ZEUS;


    //DARES
    //TODO: 30 Dares total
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
    public static final TruthOrDareRegistryEntry PIGLIN_PUNCHER;
    public static final TruthOrDareRegistryEntry PIGU;
    public static final TruthOrDareRegistryEntry PRISON_WARDEN;
    public static final TruthOrDareRegistryEntry RESPAWNER;
    public static final TruthOrDareRegistryEntry STARING_CONTEST;
    public static final TruthOrDareRegistryEntry TOOLSMITH_NETHER;
    public static final TruthOrDareRegistryEntry TOOLSMITH_OVERWORLD;
    public static final TruthOrDareRegistryEntry TOTALLY_SAFE_SOUP;
    public static final TruthOrDareRegistryEntry UNTOUCHABLE;
    public static final TruthOrDareRegistryEntry UNUSABLE;

    static {
        //TRUTHS
        ARACHNOPHOBIA = createRegistryEntry(ArachnophobiaTruth::new);
        BLOATED = createRegistryEntry(BloatedTruth::new);
        CAN_YOU_DIG_IT = createRegistryEntry(CanYouDigItTruth::new);
        FLOOR_IS_LAVA = createRegistryEntry(FloorIsLavaTruth::new);
        FLUID_FAKE_OUT = createRegistryEntry(FluidFakeOutTruth::new);
        GROUNDED = createRegistryEntry(GroundedTruth::new);
        HALF_DAMAGE_AURA = createRegistryEntry(HalfDamageAuraTruth::new);
        MINI_ME = createRegistryEntry(MiniMeTruth::new);
        MOB_DUPLICATOR = createRegistryEntry(MobDuplicatorTruth::new);
        MOB_TRANSMUTATION = createRegistryEntry(MobTransmutationTruth::new);
        NO_RESTRICTIONS = createRegistryEntry(NoRestrictionsTruth::new);
        SIMOCHI = createRegistryEntry(SimochiTruth::new);
        SNIPER = createRegistryEntry(SniperTruth::new);
        STAR_OF_THE_SHOW = createRegistryEntry(StarOfTheShowTruth::new);
        TRADE_OFF = createRegistryEntry(TradeOffTruth::new);
        TWO_WRONGS_NO_RIGHT = createRegistryEntry(TwoWrongsDontMakeARightTruth::new);
        UPDATE_AQUATIC = createRegistryEntry(UpdateAquaticTruth::new);
        ZERO_G = createRegistryEntry(ZeroGTruth::new);
        ZEUS = createRegistryEntry(ZeusTruth::new);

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
        PIGLIN_PUNCHER = createRegistryEntry(PiglinPuncherDare::new);
        PIGU = createRegistryEntry(PiguDare::new);
        PRISON_WARDEN = createRegistryEntry(PrisonWardenDare::new);
        RESPAWNER = createRegistryEntry(RespawnerDare::new);
        STARING_CONTEST = createRegistryEntry(StaringContestDare::new);
        TOOLSMITH_NETHER = createRegistryEntry(NetherToolsmithDare::new);
        TOOLSMITH_OVERWORLD = createRegistryEntry(OverworldToolsmithDare::new);
        TOTALLY_SAFE_SOUP = createRegistryEntry(TotallySafeSoupDare::new);
        UNTOUCHABLE = createRegistryEntry(UntouchableDare::new);
        UNUSABLE = createRegistryEntry(UnusableDare::new);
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
