package yeelp.truthordare.model;

import com.google.common.collect.Maps;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Map;
import java.util.UUID;

public final class ServerProgressBarState {

    private final Map<UUID, PlayerProgressBarManager> managers = Maps.newHashMap();

    private static ServerProgressBarState instance;

    public static ServerProgressBarState getInstance() {
        return instance == null ? instance = new ServerProgressBarState() : instance;
    }

    public PlayerProgressBarManager getOrCreateBarManager(PlayerEntity player) {
        return this.managers.computeIfAbsent(player.getUuid(), (uuid) -> new PlayerProgressBarManager(player));
    }

    public void removeBarManager(PlayerEntity player) {
        this.managers.remove(player.getUuid());
    }
}
