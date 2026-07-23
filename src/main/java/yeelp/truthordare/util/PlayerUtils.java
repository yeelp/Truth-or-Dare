package yeelp.truthordare.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.Objects;
import java.util.Optional;

public abstract class PlayerUtils {

    private PlayerUtils() {
        throw new RuntimeException("PlayerUtils not to be instantiated!");
    }

    public static Optional<ServerPlayerEntity> getServerPlayer(PlayerEntity player) {
        return Optional.ofNullable(player).filter(ServerPlayerEntity.class::isInstance).map(ServerPlayerEntity.class::cast);
    }

    public static ServerWorld getServerWorldFromPlayer(PlayerEntity player) {
        return Objects.requireNonNull(player.getEntityWorld().getServer()).getWorld(player.getEntityWorld().getRegistryKey());
    }
}
