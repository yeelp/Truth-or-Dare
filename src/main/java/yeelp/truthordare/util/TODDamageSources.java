package yeelp.truthordare.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.DynamicRegistryManager;
import yeelp.truthordare.ModConsts;

public interface TODDamageSources {
    DamageSourceReference LOST_DARE = new DamageSourceReference(ModConsts.LOST_DARE_ID),
            SNIPED = new DamageSourceReference(ModConsts.SNIPED_ID),
            TRANSMUTED = new DamageSourceReference(ModConsts.TRANSMUTED_ID),
            LONELINESS = new DamageSourceReference(ModConsts.LONELINESS_ID),
            HEALING = new DamageSourceReference(ModConsts.HEALING_ID);

    static DamageSource lostDare(DynamicRegistryManager manager) {
        return LOST_DARE.getDamageSource(manager);
    }

    static DamageSource sniped(DynamicRegistryManager manager, Entity attacker) {
        return SNIPED.getDamageSource(manager, attacker);
    }

    static DamageSource transmuted(DynamicRegistryManager manager) {
        return TRANSMUTED.getDamageSource(manager);
    }

    static DamageSource loneliness(DynamicRegistryManager manager) {
        return LONELINESS.getDamageSource(manager);
    }

    static DamageSource healing(DynamicRegistryManager manager) {
        return HEALING.getDamageSource(manager);
    }
}
