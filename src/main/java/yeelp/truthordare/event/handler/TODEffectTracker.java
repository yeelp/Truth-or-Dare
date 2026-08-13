package yeelp.truthordare.event.handler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Pair;
import yeelp.truthordare.ModConfig;
import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.PlayerTickCallback;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.model.ServerProgressBarState;
import yeelp.truthordare.network.TODChoicePayload;
import yeelp.truthordare.network.TruthOrDareNetworkInfo;
import yeelp.truthordare.util.PlayerUtils;

import java.util.Map;
import java.util.Queue;
import java.util.UUID;

@NeedsInitialization(name = TODInitialization.EFFECT_TRACKER)
public final class TODEffectTracker implements PlayerTickCallback {

    private static final Map<UUID, Pair<ITruthOrDare, ITruthOrDare>> CACHED_CHOICES = Maps.newHashMap();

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
            ServerProgressBarState.getInstance().getOrCreateBarManager(player).tick();
            effectsToRemove.forEach(ptodes::removeTruthOrDare);
            ptodes.tickGracePeriod();
            if(!player.isDead() && ptodes.hasGracePeriodExpired() && ptodes.isEmpty() && !CACHED_CHOICES.containsKey(player.getUuid())) {
                prompt(player);
            }
        });
    }

    public static void prompt(PlayerEntity player) {
        Pair<ITruthOrDare, ITruthOrDare> choices = ModConfig.getInstance().game.gameMode.option().pickTruthsOrDares(player);
        CACHED_CHOICES.put(player.getUuid(), choices);
        PlayerUtils.getServerPlayer(player).ifPresent(new TODChoicePayload(new TruthOrDareNetworkInfo(choices.getLeft()), new TruthOrDareNetworkInfo(choices.getRight()))::send);
    }

    public static void pickChoice(PlayerEntity player, TODChoicePayload payload) {
        Pair<ITruthOrDare, ITruthOrDare> choices = CACHED_CHOICES.remove(player.getUuid());
        ITruthOrDare left = choices.getLeft(), right = choices.getRight(), tod = payload.left().id().equals(left.getName()) ? left : right;
        TODAPI.mutator.addNewTruthOrDare(player, tod);
        player.sendMessage(Text.of(tod.getDescription()), false);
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
