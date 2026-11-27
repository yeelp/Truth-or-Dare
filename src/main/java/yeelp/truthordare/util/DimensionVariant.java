package yeelp.truthordare.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public enum DimensionVariant {
    OVERWORLD("overworld", World.OVERWORLD),
    NETHER("nether", World.NETHER),
    END("end", World.END);

    private final String nameSuffix;
    private final RegistryKey<World> dimensionKey;

    DimensionVariant(String nameSuffix, RegistryKey<World> dimensionKey) {
        this.nameSuffix = nameSuffix;
        this.dimensionKey = dimensionKey;
    }

    public String addNameSuffix(String nameBase) {
        return nameBase.concat(this.nameSuffix);
    }

    public boolean isInDimension(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, this.dimensionKey);
    }
}
