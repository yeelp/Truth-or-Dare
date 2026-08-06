package yeelp.truthordare.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.Context;
import net.minecraft.network.packet.CustomPayload.Id;
import yeelp.truthordare.ModConsts.Networking;
import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.event.handler.TODEffectTracker;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.InitializationSide;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;

@NeedsInitialization(name = TODInitialization.CHOICE_RECEIVER_SERVER, sides = {InitializationSide.SERVER})
public final class TODChoicePayloadReceiverServer {

    @Initializer
    public static void init() {
        ServerPlayNetworking.registerGlobalReceiver(new Id<>(Networking.CHOICE_ID), (TODChoicePayload payload, Context ctx) -> TODEffectTracker.pickChoice(ctx.player(), payload));
    }
}
