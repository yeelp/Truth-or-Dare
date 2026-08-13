package yeelp.truthordare.model.dares;

import yeelp.truthordare.model.ITruthOrDare;

import java.util.Optional;

/**
 * The root of the dare hierarchy. All dares must implement this interface.
 *
 * @author Yeelp
 */
public interface IDare extends ITruthOrDare {
    @Override
    default boolean isTruth() {
        return false;
    }

    /**
     * Mark the dare as having been completed.
     */
    void markCompleted();

    /**
     * Force the dare to be completed, this will end with dare without being punished, but will not count as having completed the dare.
     */
    void forceComplete();

    /**
     * Has the dare been completed?
     * @return {@code true} if the dare has been completed.
     */
    boolean isCompleted();

    /**
     * Get additional text to display in the progress bar
     * @return And {@link Optional} wrapping any additional text to display, or an empty Optional if no additional text should be displayed.
     */
    Optional<String> getProgressBarText();
}
