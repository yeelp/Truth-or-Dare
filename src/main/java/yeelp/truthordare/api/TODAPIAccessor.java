package yeelp.truthordare.api;

import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.model.PlayerTruthOrDareEffectState;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;

import java.util.Optional;

/**
 * A Collection of methods for reading player state
 *
 * @author Yeelp
 */
public interface TODAPIAccessor {

    /**
     * Get a player's effect state. Modifications made here are NOT synced to the server directly!
     *
     * @param player player to target
     * @return This player's {@link PlayerTruthOrDareEffectState}.
     */
    PlayerTruthOrDareEffectState getPlayerTruthOrDareEffectState(PlayerEntity player);

    /**
     * Get the active {@link ITruthOrDare} instance on this player.
     *
     * @param player player to target
     * @param clazz  the class of the truth or dare to get
     * @param <E>    The type of the Truth or Dare
     * @return An {@link Optional} wrapping the result if it exists, otherwise an empty Optional.
     */
    <E extends ITruthOrDare> Optional<E> getTruthOrDare(PlayerEntity player, Class<E> clazz);

    /**
     * Check if a truth or dare is active on a player
     *
     * @param player player to check
     * @param entry  the registry entry of the truth or dare to check for
     * @return {@code true} if the truth or dare is active on the player, {@code false} if not
     */
    boolean isTruthOrDareActive(PlayerEntity player, TruthOrDareRegistryEntry entry);

    /**
     * Has the initial grace period before prompts can be given expired on this player?
     *
     * @param player player to check
     * @return {@code true} if the initial grace period for this player has expired.
     */
    default boolean hasGracePeriodExpired(PlayerEntity player) {
        return this.getPlayerTruthOrDareEffectState(player).hasGracePeriodExpired();
    }
}
