package yeelp.truthordare.model.truths;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.AbstractSkeletonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityHurtCallback;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.TODDamageSources;

public final class SniperTruth extends AbstractTruth implements LivingEntityHurtCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(3);
    private static final String DESC = "For %s, Skeletons instantly kill you if they shoot you.".formatted(Lib.convertTicksToTime(DURATION));

    public SniperTruth() {
        super(DURATION);
    }

    @Override
    public String getName() {
        return "sniper";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        LivingEntityHurtCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return !PlayerUtils.isPlayerInDimension(player, World.END);
    }

    @Override
    public Float apply(LivingEntity livingEntity, DamageSource damageSource, Float aFloat) {
        if(livingEntity instanceof PlayerEntity player && damageSource.getAttacker() instanceof AbstractSkeletonEntity && damageSource.getSource() instanceof ArrowEntity && TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.SNIPER)) {
            player.damage(PlayerUtils.getServerWorldFromPlayer(player), TODDamageSources.sniped(player.getRegistryManager(), damageSource.getAttacker()), Float.MAX_VALUE);
        }
        return aFloat;
    }
}
