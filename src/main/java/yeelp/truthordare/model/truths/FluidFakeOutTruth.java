package yeelp.truthordare.model.truths;

import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.model.IClientSideSyncable;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;

public final class FluidFakeOutTruth extends AbstractTruth implements IClientSideSyncable {
    private static final int DURATION = Lib.convertMinutesToTicks(3);
    private static final String DESCRIPTION = "For %s, Water acts like Lava (and vice versa)".formatted(Lib.convertTicksToTime(DURATION));
    public FluidFakeOutTruth() {
        super(DURATION);
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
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
        return "Fluid Fake Out";
    }

    @Override
    public String getName() {
        return "fluidfakeout";
    }

    @Override
    public TruthOrDareRegistryEntry getRegistryEntry() {
        return TruthsAndDares.FLUID_FAKE_OUT;
    }
}
