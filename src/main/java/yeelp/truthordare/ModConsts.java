package yeelp.truthordare;

import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public interface ModConsts {
    String MODID = "truthordare";
    String MOD_NAME = "Truth or Dare";
    String LOST_DARE_ID = "lostdare";

    RegistryKey<DamageType> LOST_DARE_DAMAGE_KEY = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, TruthOrDare.createIdentifier(LOST_DARE_ID));

    interface TODInitialization {
        String EFFECTS = "effects";
        String EFFECT_TRACKER = "effect tracker";
        String API = "TOD API";
        String CHOICE_PAYLOAD = "Choice Prompt";
        String CHOICE_RECEIVER_CLIENT = "Choice Receiver Client";
        String CHOICE_RECEIVER_SERVER = "Choice Receiver Server";
        String TOD_COMMAND = "TOD Command";
    }

    interface Networking {
        Identifier CHOICE_ID = TruthOrDare.createIdentifier("choice");
    }
}
