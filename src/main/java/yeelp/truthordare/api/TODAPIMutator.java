package yeelp.truthordare.api;

import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.model.PlayerTruthOrDareEffectState;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;

import java.util.function.Consumer;

/**
 * A collection of methods for modifying player state
 *
 * @author Yeelp
 */
public interface TODAPIMutator {

    /**
     * Add a new {@link ITruthOrDare} to a player. This overwrites any previous truth or dare of the same type that might be active.
     * @param player player to target
     * @param effect effect to add
     */
    void addNewTruthOrDare(PlayerEntity player, ITruthOrDare effect);

    /**
     * Remove a {@link ITruthOrDare} from a player.
     * @param player the player to remove the effect from. After this method returns, this player won't have any instance of this truth or dare active on them.
     * @param entry the registry entry of the {@link ITruthOrDare} to remove.
     * @return {@code true} if the truth or dare was removed (i.e. it existed on the target before this method call), {@code false} if not (the effect never existed on the target).
     */
    boolean removeTruthOrDare(PlayerEntity player, TruthOrDareRegistryEntry entry);

    /**
     * Remove all truths or dares active on this player
     * @param player player to remove all truths or dares from.
     */
    void clear(PlayerEntity player);

    /**
     * Modify a player's {@link PlayerTruthOrDareEffectState}. This utility method eliminates overhead as it wraps the modification in a "get ServerState" type method and marks the active {@link yeelp.truthordare.model.ServerState} as dirty
     * @param player player whose effect state will be altered
     * @param action modification to make
     */
    void modifyEffectState(PlayerEntity player, Consumer<PlayerTruthOrDareEffectState> action);

    /**
     * Give the specified player a grace period whereupon they will not receive truth or dare question prompts. Any existing truths or dares remain in effect.
     * @param player player to grant the grace period to
     * @param time the amount of time to grant.
     */
    void grantGracePeriod(PlayerEntity player, int time);

    /**
     * Prematurely end the player's grace period. If this player has no truths or dares active, this will immediately give them a prompt.
     * @param player player to remove grace period from.
     */
    void endGracePeriod(PlayerEntity player);
}
