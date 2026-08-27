package yeelp.truthordare.model.dares;

import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.util.Lib;

import java.util.Optional;

public final class EmptyHandedDare extends AbstractDare {
    private static final int DURATION = Lib.convertSecondsToTicks(30);
    private static final String DESC = "Empty your whole inventory in %s!".formatted(Lib.convertTicksToTime(DURATION));

    public EmptyHandedDare() {
        super(DURATION);
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        if(player.getInventory().isEmpty()) {
            this.markCompleted();
        }
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "emptyhanded";
    }

    @Override
    public String getDisplayName() {
        return "Empty Handed";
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
        return !player.getInventory().isEmpty();
    }

}
