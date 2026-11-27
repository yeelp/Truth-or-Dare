package yeelp.truthordare.model.truths;

import net.minecraft.entity.LazyEntityReference;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Activity;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.entity.passive.GoatEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.mixin.FoxEntityASMMixin;
import yeelp.truthordare.mixin.MobEntityASMMixin;
import yeelp.truthordare.util.Lib;

import java.util.function.BiPredicate;

public final class StarOfTheShowTruth extends AbstractTruthAura {
    private static final int DURATION = Lib.convertMinutesToTicks(3);
    private static final int RADIUS = 32;
    private static final String DESC = "For %s, all mobs within %d blocks will be drawn to attack you, if they can.".formatted(Lib.convertTicksToTime(DURATION), RADIUS);
    private static final BiPredicate<? super LivingEntity, PlayerEntity> FILTER = (entity, player) -> entity instanceof LlamaEntity || entity.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE) != null || entity.getAttacker() != player;

    public StarOfTheShowTruth() {
        super(DURATION, RADIUS);
    }

    @Override
    public String getName() {
        return "staroftheshow";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        //nothing
    }

    //TODO maybe check goat activity, keep list of aggro'd mobs to unset after?
    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        super.tickAdditionalEffectLogic(player);
        player.getEntityWorld().getEntitiesByClass(LivingEntity.class, this.getAura(player), (entity) -> FILTER.test(entity, player)).forEach((entity) -> {
            if(entity instanceof Angerable angerable) {
                angerable.setAngryAt(LazyEntityReference.of(player));
                angerable.setAngerDuration(this.durationRemaining());
            }
            if(entity instanceof MobEntity mob) {
                mob.setTarget(player);
                ((MobEntityASMMixin) entity).getGoalSelector().getGoals().forEach((g) -> {
                    if(g.getGoal() instanceof FleeEntityGoal) {
                        g.stop();
                    }
                });
            }
            if(entity instanceof FoxEntity fox) {
                FoxEntityASMMixin foxMixin = (FoxEntityASMMixin) fox;
                foxMixin.invokeSetAggressive(true);
                foxMixin.invokeSetChasing(false);
                foxMixin.invokeSetCrouching(false);
                foxMixin.invokeSetRollingHead(false);
                foxMixin.invokeSetSitting(false);
                foxMixin.invokeSetSleeping(false);
                foxMixin.invokeSetWalking(false);
            }
            if(entity instanceof GoatEntity goat) {
                goat.getBrain().doExclusively(Activity.RAM);
            }
            entity.setAttacker(player);
        });
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    @Override
    public String getDisplayName() {
        return "Star of the Show";
    }
}
