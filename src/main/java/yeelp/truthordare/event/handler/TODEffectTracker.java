package yeelp.truthordare.event.handler;

import com.google.common.collect.Lists;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Pair;
import yeelp.truthordare.ModConfig;
import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.PlayerTickCallback;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.util.PlayerUtils;

import java.util.Queue;

@NeedsInitialization(name = TODInitialization.EFFECT_TRACKER)
public final class TODEffectTracker implements PlayerTickCallback {

    @Override
    public void accept(PlayerEntity player) {
        if(player.getEntityWorld().isClient() || player.isDead() || player.isSpectator() || (player.isCreative() && ModConfig.getInstance().game.affectCreativePlayers.option()) || PlayerUtils.getServerPlayer(player).filter((p) -> p.notInAnyWorld).isPresent()) {
            return;
        }
        TODAPI.mutator.modifyEffectState(player, (ptodes) -> {
            Queue<ITruthOrDare> effectsToRemove = Lists.newLinkedList();
            for(ITruthOrDare tod : ptodes) {
                if(tickTruthOrDare(player, tod)) {
                    effectsToRemove.add(tod);
                }
            }
            effectsToRemove.forEach(ptodes::removeTruthOrDare);
            ptodes.tickGracePeriod();
            if(ptodes.hasGracePeriodExpired() && ptodes.isEmpty()) {
                Pair<ITruthOrDare, ITruthOrDare> choices = ModConfig.getInstance().game.gameMode.option().pickTruthsOrDares(player);
                //TODO send screen payload to client to choose truth or dare, pass difficulty option to show info or not
            }
        });
    }

    @Initializer
    public static void register() {
        PlayerTickCallback.EVENT.register(new TODEffectTracker());
    }

    private static boolean tickTruthOrDare(PlayerEntity player, ITruthOrDare tod) {
        tod.tick(player);
        return tod.durationRemaining() <= 0;
    }

    @Override
    public int priority() {
        return 10;
    }
}
