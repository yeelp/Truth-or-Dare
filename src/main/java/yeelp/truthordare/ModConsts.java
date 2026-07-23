package yeelp.truthordare;

import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public interface ModConsts {
    String MODID = "truthordare";
    String MOD_NAME = "Truth or Dare";
    String LOST_DARE_ID = "lostdare";

    RegistryKey<DamageType> LOST_DARE_DAMAGE_KEY = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, TruthOrDare.createIdentifier(LOST_DARE_ID));

    interface TODInitialization {
        String EFFECTS = "effects";
        String EFFECT_TRACKER = "effect tracker";
        String API = "TOD API";
    }
}
