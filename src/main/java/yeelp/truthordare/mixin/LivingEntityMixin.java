package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Attackable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.waypoint.ServerWaypoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.*;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.model.truths.SimochiTruth;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements Attackable, ServerWaypoint {

    public LivingEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @ModifyVariable(method = "damage", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float onHurt(float amount, @Local(argsOnly = true) DamageSource source) {
        LivingEntity entity = (LivingEntity) (Object) this;
        return LivingEntityHurtCallback.EVENT.invoker().apply(entity, source, amount);
    }

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;onDeath(Lnet/minecraft/entity/damage/DamageSource;)V"))
    private void beforeDeath(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        LivingEntityDeathCallback.EVENT.invoker().onDeath(world, entity, source);
    }

    @Inject(method = "getNextAirOnLand", at = @At("HEAD"), cancellable = true)
    private void onGetNextAirOnLand(int air, CallbackInfoReturnable<Integer> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if(entity instanceof PlayerEntity player && TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.UPDATE_AQUATIC)) {
            cir.setReturnValue(air);
        }
    }

    @Inject(method = "canBreatheInWater", at = @At("HEAD"), cancellable = true)
    private void changeCanBreatheUnderwater(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if(entity instanceof PlayerEntity player && TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.UPDATE_AQUATIC)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "consumeItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;finishUsing(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/item/ItemStack;"))
    private void onConsume(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        LivingEntityUseItemCallback.EVENT.invoker().accept(entity, entity.getActiveItem());
    }

    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private void onJump(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if(LivingEntityAllowJumpCallback.EVENT.invoker().test(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "dropLoot(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/damage/DamageSource;ZLnet/minecraft/registry/RegistryKey;)V", at = @At("HEAD"), cancellable = true)
    private void onDropLoot(ServerWorld world, DamageSource damageSource, boolean causedByPlayer, RegistryKey<LootTable> lootTableKey, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if(LivingEntityAllowDropsCallback.EVENT.invoker().test(entity, damageSource)) {
            ci.cancel();
        }
    }

    @ModifyVariable(method = "heal", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float changeHeal(float original) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if(entity instanceof PlayerEntity player) {
             return SimochiTruth.processHeal(player, original);
        }
        return original;
    }
}
