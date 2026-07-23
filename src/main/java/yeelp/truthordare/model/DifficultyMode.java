package yeelp.truthordare.model;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import yeelp.truthordare.ModConsts;
import yeelp.truthordare.util.PlayerUtils;

public enum DifficultyMode {
    EASY(true) {
        private static final int EFFECT_DURATION = 100;
        private static final int WITHER_EFFECT_STRENGTH = 2;
        private static final int HUNGER_EFFECT_STRENGTH = 5;
        @Override
        public void onFailedDare(PlayerEntity player) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, EFFECT_DURATION, WITHER_EFFECT_STRENGTH, false, false));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, EFFECT_DURATION, HUNGER_EFFECT_STRENGTH, false, false));
        }
    },
    NORMAL {
        @Override
        public void onFailedDare(PlayerEntity player) {
            player.damage(PlayerUtils.getServerWorldFromPlayer(player), DifficultyMode.getLostDareDamageSource(player.getRegistryManager()), Float.MAX_VALUE);
        }
    },
    HARD {
        @Override
        public void onFailedDare(PlayerEntity player) {
            player.getInventory().clear();
            NORMAL.onFailedDare(player);
        }
    },
    VERY_HARD {
        @Override
        public void onFailedDare(PlayerEntity player) {
            PlayerUtils.getServerPlayer(player).ifPresent((p) -> p.setSpawnPoint(null, false));
            HARD.onFailedDare(player);
        }
    };

    private static DamageSource lostDareDamageSource;
    private final boolean showInfo;

    DifficultyMode(boolean showInfo) {
        this.showInfo = showInfo;
    }

    DifficultyMode() {
        this(false);
    }

    public abstract void onFailedDare(PlayerEntity player);

    public boolean shouldShowInfo() {
        return this.showInfo;
    }

    private static DamageSource getLostDareDamageSource(DynamicRegistryManager manager) {
        return lostDareDamageSource != null ? lostDareDamageSource : (lostDareDamageSource = new DamageSource(manager.getOrThrow(RegistryKeys.DAMAGE_TYPE).getOrThrow(ModConsts.LOST_DARE_DAMAGE_KEY)));
    }
}
