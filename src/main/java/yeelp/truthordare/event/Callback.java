package yeelp.truthordare.event;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.NotNull;

public interface Callback extends Comparable<Callback> {
    default int priority() {
        return 0;
    }

    @Override
    default int compareTo(@NotNull Callback o) {
        return -(this.priority() - o.priority());
    }

    static boolean isNonPlayerOrClientSided(Entity entity) {
        return entity.getEntityWorld().isClient() || !(entity instanceof PlayerEntity);
    }

    interface SidedCallback extends Callback {
        enum Side {
            CLIENT,
            SERVER
        }
    }
}
