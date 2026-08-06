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

    void markCompleted();

    boolean isCompleted();

    Optional<String> getProgressBarText();
}
