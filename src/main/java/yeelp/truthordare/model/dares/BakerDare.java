package yeelp.truthordare.model.dares;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.PlayerCraftedCallback;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

import java.util.Optional;

public final class BakerDare extends AbstractDare implements PlayerCraftedCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(10);
    private static final String DESC = "Bake a Cake in %s!".formatted(Lib.convertTicksToTime(DURATION));

    public BakerDare() {
        super(DURATION);
    }

    @Override
    public void accept(PlayerEntity player, Integer amount, ItemStack result) {
        if(player.getEntityWorld().isClient() || result.getItem() != Items.CAKE) {
            return;
        }
        TODAPI.accessor.getTruthOrDare(player, this.getClass()).ifPresent(BakerDare::markCompleted);
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        //nothing
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "baker";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        PlayerCraftedCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, World.OVERWORLD);
    }

    @Override
    public void apply(PlayerEntity player) {
        //nothing
    }
}
