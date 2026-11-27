package yeelp.truthordare.model.dares;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.ItemUseCallbacks.ItemUseCallback;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

import java.util.Optional;
import java.util.function.Predicate;

public final class DragonMintDare extends AbstractDare implements ItemUseCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(1);
    private static final String DESC = "Get some Dragon's Breath in %s.".formatted(Lib.convertTicksToTime(DURATION));
    private static final Predicate<ItemStack> DRAGON_BREATH_CHECK = (stack) -> stack.getItem() == Items.DRAGON_BREATH;
    private int countBefore = -1;

    public DragonMintDare() {
        super(DURATION);
    }

    @Override
    public void onItemUsePost(ServerPlayerEntity player, World world, ItemStack stack, Hand hand, ActionResult result) {
        TODAPI.accessor.getTruthOrDare(player, DragonMintDare.class).ifPresent((dare) -> {
            if(result instanceof ActionResult.Success success) {
                ItemStack resultStack = success.getNewHandStack();
                if(resultStack != null && PlayerUtils.getItemCount(player, DRAGON_BREATH_CHECK) == dare.countBefore + 1) {
                    dare.markCompleted();
                }
            }
        });
    }

    @Override
    public boolean onItemUsePre(Side side, PlayerEntity player, World world, ItemStack stack, Hand hand) {
        if(side == Side.CLIENT) {
            return false;
        }
        if(stack.getItem() == Items.GLASS_BOTTLE) {
            TODAPI.accessor.getTruthOrDare(player, DragonMintDare.class).ifPresent((dare) -> dare.countBefore = PlayerUtils.getItemCount(player, DRAGON_BREATH_CHECK));
        }
        return false;
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "dragonmint";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        ItemUseCallback.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return PlayerUtils.isPlayerInDimension(player, World.END);
    }

    @Override
    public String getDisplayName() {
        return "Dragon Mint";
    }
}
