package yeelp.truthordare.api.impl;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.include.com.google.common.collect.Lists;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.api.TODAPIAccessor;
import yeelp.truthordare.api.TODAPIMutator;
import yeelp.truthordare.model.*;
import yeelp.truthordare.model.dares.IDare;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public enum TODAPIImpl implements TODAPIAccessor, TODAPIMutator {
    INSTANCE;

    TODAPIImpl() {
        TODAPI.accessor = this;
        TODAPI.mutator = this;
    }

    //-------------ACCESSOR----------------

    @Override
    public PlayerTruthOrDareEffectState getPlayerTruthOrDareEffectState(PlayerEntity player) {
        return getEffectStateFromServerState(getServerState(player), player);
    }

    @Override
    public <E extends ITruthOrDare> Optional<E> getTruthOrDare(PlayerEntity player, Class<E> clazz) {
        Iterator<ITruthOrDare> it = getPlayerTruthOrDareEffectState(player).iterator();
        ITruthOrDare effect;
        while(it.hasNext()) {
            if(clazz.isInstance(effect = it.next())) {
                return Optional.of(clazz.cast(effect));
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean isTruthOrDareActive(PlayerEntity player, TruthOrDareRegistryEntry entry) {
        return this.getPlayerTruthOrDareEffectState(player).isTruthOrDareActive(entry);
    }

    //--------------MUTATOR---------------

    @Override
    public void addNewTruthOrDare(PlayerEntity player, ITruthOrDare effect) {
        alterServerState(player, (state) -> {
            getEffectStateFromServerState(state, player).addNewEffect(player, effect);
            ServerProgressBarState.getInstance().getOrCreateBarManager(player).setTruthOrDareBar(effect);
        });
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean removeTruthOrDare(PlayerEntity player, TruthOrDareRegistryEntry entry) {
        if(!this.isTruthOrDareActive(player, entry)) {
            return false;
        }
        //don't need to remove truth or dare progress bar, when it next ticks, it will clean itself up.
        alterServerState(player, (state) -> {
            PlayerTruthOrDareEffectState ptodes = getEffectStateFromServerState(state, player);
            Iterator<ITruthOrDare> it = ptodes.iterator();
            ITruthOrDare tod;
            while(!entry.is(tod = it.next()));
            if(tod.isDare()) {
                ((IDare) tod).forceComplete();
            }
            tod.end(player);
            ptodes.removeTruthOrDare(tod);
        });
        return true;
    }

    @Override
    public void clear(PlayerEntity player) {
        Collection<ITruthOrDare> effects = Lists.newArrayList();
        this.getPlayerTruthOrDareEffectState(player).forEach(effects::add);
        //same as remove, don't need to clear the bars, they will do it themselves.
        alterServerState(player, (state) -> {
            PlayerTruthOrDareEffectState ptodes = getEffectStateFromServerState(state, player);
            effects.forEach((tod) -> {
                if(tod.isDare()) {
                    ((IDare) tod).forceComplete();
                }
                tod.end(player);
            });
            effects.forEach(ptodes::removeTruthOrDare);
        });
    }

    @Override
    public void modifyEffectState(PlayerEntity player, Consumer<PlayerTruthOrDareEffectState> action) {
        alterServerState(player, (state) -> action.accept(getEffectStateFromServerState(state, player)));
    }

    @Override
    public void grantGracePeriod(PlayerEntity player, int time) {
        alterServerState(player, (state) -> {
            getEffectStateFromServerState(state, player).grantGracePeriod(time);
            ServerProgressBarState.getInstance().getOrCreateBarManager(player).setGracePeriodBar(time);
        });
    }

    @Override
    public void endGracePeriod(PlayerEntity player) {
        //don't need to remove grace period bar, when it next ticks, it will see the duration as being depleted and clean itself up.
        alterServerState(player, (state) -> getEffectStateFromServerState(state, player).endGracePeriod());
    }

    //---------------MISC--------------

    private static ServerState getServerState(PlayerEntity player) {
        return ServerState.getServerState(Objects.requireNonNull(player.getEntityWorld().getServer()));
    }

    private static PlayerTruthOrDareEffectState getEffectStateFromServerState(ServerState state, PlayerEntity player) {
        return state.getEffectState(player.getUuid());
    }

    private static void alterServerState(PlayerEntity player, Consumer<ServerState> alteration) {
        ServerState state = getServerState(player);
        alteration.accept(state);
        state.markDirty();
    }
}
