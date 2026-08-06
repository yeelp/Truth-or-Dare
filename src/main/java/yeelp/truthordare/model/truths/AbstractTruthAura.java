package yeelp.truthordare.model.truths;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public abstract class AbstractTruthAura extends AbstractTruth {
    private final int radius;

    protected AbstractTruthAura(int duration, int radius) {
        super(duration);
        this.radius = radius;
    }

    protected Box getAura(BlockPos pos) {
        return Box.from(BlockBox.create(pos.east(this.radius).north(this.radius).up(this.radius), pos.west(this.radius).south(this.radius).down(this.radius)));
    }

    protected Box getAura(PlayerEntity player) {
        return this.getAura(player.getBlockPos());
    }
}
