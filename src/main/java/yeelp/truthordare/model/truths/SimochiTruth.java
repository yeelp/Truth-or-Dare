package yeelp.truthordare.model.truths;

import com.google.common.collect.Sets;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.HungerConstants;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.PlayerDamageCallback;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.TODDamageSources;

import java.util.Set;

public final class SimochiTruth extends AbstractTruth implements PlayerDamageCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(2);
    private static final String DESC = "For %s, any health/hunger healing is swapped with health/hunger damage instead.".formatted(Lib.convertTicksToTime(DURATION));
    private boolean allowHeal = false;
    private static final Set<HungerManager> AFFECTED_HUNGER_MANAGERS = Sets.newHashSet();

    public SimochiTruth() {
        super(DURATION);
    }

    @Override
    public String getName() {
        return "simochi";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        PlayerDamageCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return player.getHealth() < player.getMaxHealth();
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        super.tickAdditionalEffectLogic(player);
        AFFECTED_HUNGER_MANAGERS.add(player.getHungerManager());
    }

    @Override
    public void apply(PlayerEntity player) {
        super.apply(player);
        AFFECTED_HUNGER_MANAGERS.add(player.getHungerManager());
    }

    @Override
    public void end(PlayerEntity player) {
        super.end(player);
        AFFECTED_HUNGER_MANAGERS.remove(player.getHungerManager());
    }

    public static float processHeal(PlayerEntity player, float amount) {
        if(TODAPI.accessor.getTruthOrDare(player, SimochiTruth.class).filter((truth) -> !truth.allowHeal).isPresent()) {
            player.damage(PlayerUtils.getServerWorldFromPlayer(player), TODDamageSources.healing(player.getRegistryManager()), amount);
            return 0.0f;
        }
        return amount;
    }

    public static float processHungerSatGain(HungerManager manager, float amount) {
        if(!AFFECTED_HUNGER_MANAGERS.contains(manager)) {
            return amount;
        }
        return -amount;
    }

    public static boolean allowSaturationGain(HungerManager manager) {
        return AFFECTED_HUNGER_MANAGERS.contains(manager) && manager.getFoodLevel() >= HungerConstants.FULL_FOOD_LEVEL;
    }

    @Override
    public Float apply(PlayerEntity player, DamageSource damageSource, Float aFloat) {
        if(damageSource.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return aFloat;
        }
        return TODAPI.accessor.getTruthOrDare(player, SimochiTruth.class).map((truth) -> {
            truth.allowHeal = true;
            player.heal(aFloat);
            truth.allowHeal = false;
            return 0.0f;
        }).orElse(aFloat);
    }
}
