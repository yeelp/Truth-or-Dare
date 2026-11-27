package yeelp.truthordare.model;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.TODDamageSources;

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
            player.damage(PlayerUtils.getServerWorldFromPlayer(player), TODDamageSources.lostDare(player.getRegistryManager()), Float.MAX_VALUE);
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
}
