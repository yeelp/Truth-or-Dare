package yeelp.truthordare.model.truths;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.World.ExplosionSourceType;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.Callback;
import yeelp.truthordare.event.LivingEntityUseItemCallback;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

public final class BloatedTruth extends AbstractTruth implements LivingEntityUseItemCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(5);
    private static final String DESC = "For %s, eating anything makes you explode.".formatted(Lib.convertTicksToTime(DURATION));
    private static final float EXPLOSION_POWER_MIN = 3.5f, EXPLOSION_POWER_MAX = 7.0f;

    public BloatedTruth() {
        super(DURATION);
    }

    @Override
    public void accept(LivingEntity livingEntity, ItemStack itemStack) {
        if(Callback.isNonPlayerOrClientSided(livingEntity)) {
            return;
        }
        PlayerEntity player = (PlayerEntity) livingEntity;
        if(TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.BLOATED) && itemStack.get(DataComponentTypes.FOOD) != null) {
            World world = PlayerUtils.getServerWorldFromPlayer(player);
            world.createExplosion(null, Explosion.createDamageSource(world, player), new ExplosionBehavior(), player.getX(), player.getY(), player.getZ(), Lib.getRNG().nextFloat(EXPLOSION_POWER_MIN, EXPLOSION_POWER_MAX), true, ExplosionSourceType.MOB);
        }
    }

    @Override
    public String getName() {
        return "bloated";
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
        return true;
    }
}
