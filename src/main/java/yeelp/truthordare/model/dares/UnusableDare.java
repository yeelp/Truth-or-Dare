package yeelp.truthordare.model.dares;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.BlockInteractCallback;
import yeelp.truthordare.event.ItemUseCallbacks;
import yeelp.truthordare.event.ItemUseCallbacks.Post;
import yeelp.truthordare.util.Lib;

import java.util.Optional;

public final class UnusableDare extends AbstractFailableDare implements ItemUseCallbacks.Post, BlockInteractCallback {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(2, 30);
    private static final String DESC = "Don't use any held items (or place blocks) for %s!".formatted(Lib.convertTicksToTime(DURATION));

    public UnusableDare() {
        super(DURATION);
    }

    @Override
    public void onItemUsePost(ServerPlayerEntity player, World world, ItemStack stack, Hand hand, ActionResult result) {
        if(result != ActionResult.PASS) {
            failDare(player);
        }
    }

    @Override
    public ActionResult apply(ActionResult actionResult, PlayerEntity player, BlockState state) {
        if(actionResult != ActionResult.PASS && actionResult != ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION) {
            failDare(player);
            return ActionResult.PASS;
        }
        return actionResult;
    }

    private static void failDare(PlayerEntity player) {
        TODAPI.accessor.getTruthOrDare(player, UnusableDare.class).ifPresent(AbstractFailableDare::markFailed);
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "unusable";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        Post.EVENT.register(this);
        BlockInteractCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return !player.getInventory().isEmpty();
    }
}
