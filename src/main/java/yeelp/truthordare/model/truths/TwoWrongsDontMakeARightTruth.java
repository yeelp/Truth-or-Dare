package yeelp.truthordare.model.truths;

import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.model.IClientSideSyncable;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;

public final class TwoWrongsDontMakeARightTruth extends AbstractTruth implements IClientSideSyncable {
    private static final int DURATION = Lib.convertMinutesToTicks(5);
    private static final String DESC = "For %s, you can't turn to the right.".formatted(Lib.convertTicksToTime(DURATION));

    public TwoWrongsDontMakeARightTruth() {
        super(DURATION);
    }

    @Override
    public String getName() {
        return "twowrongsdontmakearight";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        //nothing
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    @Override
    public String getDisplayName() {
        return "Two Wrongs Don't Make a Right";
    }

    @Override
    public TruthOrDareRegistryEntry getRegistryEntry() {
        return TruthsAndDares.TWO_WRONGS_NO_RIGHT;
    }
}
