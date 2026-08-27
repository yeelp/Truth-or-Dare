package yeelp.truthordare.model.dares;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.PlayerCraftedCallback;
import yeelp.truthordare.model.ITruthOrDare;

public abstract class AbstractCraftingDare extends AbstractDare implements PlayerCraftedCallback {

    private static boolean callbackRegistered = false;

    protected AbstractCraftingDare(int duration) {
        super(duration);
    }

    @Override
    public void registerCallbacks() {
        if(!callbackRegistered) {
            PlayerCraftedCallback.EVENT.register(this);
            callbackRegistered = true;
        }
    }

    protected abstract Item getTargetItem();

    @Override
    public void accept(PlayerEntity player, Integer amount, ItemStack result) {
        if(player.getEntityWorld().isClient()) {
            return;
        }
        for(ITruthOrDare tod : TODAPI.accessor.getPlayerTruthOrDareEffectState(player)) {
            if(tod instanceof AbstractCraftingDare dare && dare.getTargetItem() == result.getItem()) {
                dare.actionOnCraft();
            }
        }
    }

    protected void actionOnCraft() {
        this.markCompleted();
    }
}
