package yeelp.truthordare.api.impl;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.include.com.google.common.collect.Lists;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.api.TODAPIAccessor;
import yeelp.truthordare.api.TODAPIMutator;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.model.PlayerTruthOrDareEffectState;
import yeelp.truthordare.model.ServerState;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;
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

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public <E extends ITruthOrDare> Optional<E> getTruthOrDare(PlayerEntity player, Class<E> clazz) {
        Iterator<ITruthOrDare> it = getPlayerTruthOrDareEffectState(player).iterator();
        ITruthOrDare effect = null;
        while(it.hasNext() && !clazz.isInstance(effect = it.next()));
        return Optional.ofNullable(effect).map(clazz::cast);
    }

    @Override
    public boolean isTruthOrDareActive(PlayerEntity player, TruthOrDareRegistryEntry entry) {
        return this.getPlayerTruthOrDareEffectState(player).isTruthOrDareActive(entry);
    }

    //--------------MUTATOR---------------

    @Override
    public void addNewTruthOrDare(PlayerEntity player, ITruthOrDare effect) {
        alterServerState(player, (state) -> getEffectStateFromServerState(state, player).addNewEffect(player, effect));
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean removeTruthOrDare(PlayerEntity player, TruthOrDareRegistryEntry entry) {
        if(!this.isTruthOrDareActive(player, entry)) {
            return false;
        }
        alterServerState(player, (state) -> {
            PlayerTruthOrDareEffectState ptodes = getEffectStateFromServerState(state, player);
            Iterator<ITruthOrDare> it = ptodes.iterator();
            ITruthOrDare tod;
            while(!entry.is(tod = it.next()));
            if(tod.isDare()) {
                ((IDare) tod).markCompleted();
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
        alterServerState(player, (state) -> {
            PlayerTruthOrDareEffectState ptodes = getEffectStateFromServerState(state, player);
            effects.forEach((tod) -> {
                if(tod.isDare()) {
                    ((IDare) tod).markCompleted();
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
