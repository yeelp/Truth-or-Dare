package yeelp.truthordare.model.dares;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityDeathCallback;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

import java.util.Optional;

public final class BatKillerDare extends AbstractDare implements LivingEntityDeathCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(3);
    private static final String DESC = String.format("Kill a Bat within %s.", Lib.convertTicksToTime(DURATION));

    public BatKillerDare() {
        super(DURATION);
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
        return "batkiller";
    }

    @Override
    public String getDisplayName() {
        return "Bat Killer";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        LivingEntityDeathCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, World.OVERWORLD);
    }

    @Override
    public void apply(PlayerEntity player) {
        //nothing
    }

    @Override
    public void onDeath(ServerWorld world, LivingEntity target, DamageSource src) {
        if(src.getAttacker() instanceof PlayerEntity player && target instanceof BatEntity && !player.getEntityWorld().isClient()) {
            TODAPI.accessor.getTruthOrDare(player, this.getClass()).ifPresent(BatKillerDare::markCompleted);
        }
    }
}
