package yeelp.truthordare.model.dares;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityHurtCallback;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

import java.util.Optional;

public final class PiglinPuncherDare extends AbstractDare implements LivingEntityHurtCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(1);
    private static final String DESC = "Punch (no item in hand) a Zombified Piglin within %s!".formatted(Lib.convertTicksToTime(DURATION));

    public PiglinPuncherDare() {
        super(DURATION);
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "piglinpuncher";
    }

    @Override
    public String getDisplayName() {
        return "Piglin Puncher";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public Float apply(LivingEntity livingEntity, DamageSource damageSource, Float damage) {
        if(!(livingEntity instanceof ZombifiedPiglinEntity)) {
            return damage;
        }
        if(damageSource.getAttacker() instanceof PlayerEntity player && player.getMainHandStack().isEmpty()) {
            TODAPI.accessor.getTruthOrDare(player, this.getClass()).ifPresent(AbstractDare::markCompleted);
        }
        return damage;
    }

    @Override
    public void registerCallbacks() {
        LivingEntityHurtCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, World.NETHER);
    }
}
