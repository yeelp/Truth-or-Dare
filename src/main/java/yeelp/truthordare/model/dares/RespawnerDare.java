package yeelp.truthordare.model.dares;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import yeelp.truthordare.util.Lib;

import java.util.Optional;

public final class RespawnerDare extends AbstractCraftingDare {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(8, 30);
    private static final String DESC = "Make a Respawn Anchor within %s!".formatted(Lib.convertTicksToTime(DURATION));

    public RespawnerDare() {
        super(DURATION);
    }

    @Override
    protected Item getTargetItem() {
        return Items.RESPAWN_ANCHOR;
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "respawner";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return player.getEntityWorld().getRegistryKey() == World.NETHER;
    }
}
