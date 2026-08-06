package yeelp.truthordare.model.truths;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityHurtCallback;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;

public final class HalfDamageAuraTruth extends AbstractTruthAura implements LivingEntityHurtCallback {

    private static final int DURATION_MINUTES = 2, DURATION = Lib.convertMinutesToTicks(DURATION_MINUTES), RADIUS = 30;
    private static final String DESCRIPTION = "Mobs within %d blocks (including you) take half damage for %d minutes.".formatted(RADIUS, DURATION_MINUTES);
    public HalfDamageAuraTruth() {
        super(DURATION, RADIUS);
    }

    @Override
    public float onHurt(LivingEntity target, DamageSource source, float amount) {
        if(!target.getEntityWorld().getEntitiesByClass(PlayerEntity.class, this.getAura(target.getBlockPos()), (player) -> TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.HALF_DAMAGE_AURA)).isEmpty()) {
            return amount / 2.0f;
        }
        return amount;
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        //nothing
    }

    @Override
    public String getName() {
        return "halfdamageaura";
    }

    @Override
    public String getDisplayName() {
        return "Half Damage Aura";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void registerCallbacks() {
        LivingEntityHurtCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    @Override
    public void apply(PlayerEntity player) {
        //nothing
    }

    @Override
    public void end(PlayerEntity player) {
        //nothing
    }
}
