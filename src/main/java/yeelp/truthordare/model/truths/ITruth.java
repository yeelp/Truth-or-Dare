package yeelp.truthordare.model.truths;

import yeelp.truthordare.model.ITruthOrDare;

/**
 * The root of the Truth hierarchy. All truths must implement this interface.
 *
 * @author Yeelp
 */
public interface ITruth extends ITruthOrDare {
    @Override
    default boolean isTruth() {
        return true;
    }
}
