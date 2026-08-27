package yeelp.truthordare.model.dares;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.Callback;
import yeelp.truthordare.event.LivingEntityUseItemCallback;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

import java.util.Optional;

public final class EyeForEyeDare extends AbstractDare implements LivingEntityUseItemCallback {

    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(1, 30);
    private static final String DESC = "Eat a Spider Eye within %s.".formatted(Lib.convertTicksToTime(DURATION));

    public EyeForEyeDare() {
        super(DURATION);
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "eyeforeye";
    }

    @Override
    public String getDisplayName() {
        return "Eye for an Eye";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        LivingEntityUseItemCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, World.OVERWORLD);
    }

    @Override
    public void accept(LivingEntity livingEntity, ItemStack itemStack) {
        if(Callback.isNonPlayerOrClientSided(livingEntity)) {
            return;
        }
        if(itemStack.getItem() == Items.SPIDER_EYE) {
            TODAPI.accessor.getTruthOrDare((PlayerEntity) livingEntity, this.getClass()).ifPresent(AbstractDare::markCompleted);
        }
    }
}
