package yeelp.truthordare;

import net.minecraft.util.Identifier;

public interface ModConsts {
    String MODID = "truthordare";
    String MOD_NAME = "Truth or Dare";
    String LOST_DARE_ID = "lostdare";
    String SNIPED_ID = "sniped";
    String TRANSMUTED_ID = "transmuted";
    String LONELINESS_ID = "loneliness";
    String HEALING_ID = "healing";

    interface TODInitialization {
        String EFFECTS = "effects";
        String EFFECT_TRACKER = "effect tracker";
        String API = "TOD API";
        String CHOICE_PAYLOAD = "Choice Prompt";
        String CHOICE_RECEIVER_CLIENT = "Choice Receiver Client";
        String CHOICE_RECEIVER_SERVER = "Choice Receiver Server";
        String TOD_COMMAND = "TOD Command";
        String STATUS_PAYLOAD = "Status Payload";
        String STATUS_PAYLOAD_RECEIVER = "Status Payload Receiver";
    }

    interface Networking {
        Identifier CHOICE_ID = TruthOrDare.createIdentifier("choice");
        Identifier STATUS_ID = TruthOrDare.createIdentifier("status");
    }

    interface TODMixin {
        String ON_ENTITY_COLLISION = "onEntityCollision";
    }
}
