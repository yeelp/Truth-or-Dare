package yeelp.truthordare.client.networking;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.minecraft.util.Identifier;
import yeelp.truthordare.ModConsts.Networking;
import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.client.screen.TruthOrDareChoiceScreen;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.InitializationSide;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.network.TODChoicePayload;

@NeedsInitialization(name = TODInitialization.CHOICE_RECEIVER_CLIENT, sides = {InitializationSide.CLIENT})
public class TODChoicePayloadReceiverClient implements ClientPayloadReceiver<TODChoicePayload> {

    @Override
    public void handlePayload(TODChoicePayload todChoicePayload, Context ctx) {
        ctx.client().setScreen(new TruthOrDareChoiceScreen(todChoicePayload.left(), todChoicePayload.right()));
    }

    @Override
    public Identifier getID() {
        return Networking.CHOICE_ID;
    }

    @Initializer
    public static void init() {
        new TODChoicePayloadReceiverClient().register();
    }
}
