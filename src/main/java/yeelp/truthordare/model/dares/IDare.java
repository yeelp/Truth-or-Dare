package yeelp.truthordare.model.dares;

import yeelp.truthordare.model.ITruthOrDare;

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
}
