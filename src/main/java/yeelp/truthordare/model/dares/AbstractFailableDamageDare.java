package yeelp.truthordare.model.dares;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityHurtCallback;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.util.Lib;

import java.util.Optional;

public abstract class AbstractFailableDamageDare extends AbstractFailableDare implements LivingEntityHurtCallback {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(2, 30);
    private static final String DESC_TEMPLATE = "Don't %%s for %s".formatted(Lib.convertTicksToTime(DURATION));
    private static boolean callbacksRegistered = false;

    protected AbstractFailableDamageDare() {
        super(DURATION);
    }

    @Override
    public final Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public final String getDescription() {
        return DESC_TEMPLATE.formatted(this.getDescriptionSnippet());
    }

    @Override
    public void registerCallbacks() {
        if(callbacksRegistered) {
            return;
        }
        LivingEntityHurtCallback.EVENT.register(this);
        callbacksRegistered = true;
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    protected abstract boolean checksAttacker();

    protected abstract String getDescriptionSnippet();

    @Override
    public final Float apply(LivingEntity livingEntity, DamageSource damageSource, Float aFloat) {
        this.getFailedDare(livingEntity, false).ifPresentOrElse(AbstractFailableDare::markFailed, () -> this.getFailedDare(damageSource.getAttacker(), true).ifPresent(AbstractFailableDamageDare::markFailed));
        return aFloat;
    }

    private Optional<AbstractFailableDamageDare> getFailedDare(Entity target, boolean isAttacker) {
        if(target instanceof PlayerEntity player) {
            for(ITruthOrDare tod : TODAPI.accessor.getPlayerTruthOrDareEffectState(player)) {
                if(tod instanceof AbstractFailableDamageDare dare && (dare.checksAttacker() == isAttacker)) {
                    return Optional.of(dare);
                }
            }
        }
        return Optional.empty();
    }
}
