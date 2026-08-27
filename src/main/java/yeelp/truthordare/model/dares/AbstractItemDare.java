package yeelp.truthordare.model.dares;

import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.text.Text;
import net.minecraft.util.Pair;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

public abstract class AbstractItemDare<T> extends AbstractDareWithUUID {
    private static final String UUID_LEAST = "UUIDLeast", UUID_MOST = "UUIDMost";

    protected AbstractItemDare(int duration) {
        super(duration);
    }

    @Override
    public void apply(PlayerEntity player) {
        ItemStack stack = new ItemStack(this.getItem());
        DynamicRegistryManager manager = player.getRegistryManager();
        Pair<ComponentType<T>, T> comp = this.getComponent(manager);
        stack.set(comp.getLeft(), comp.getRight());
        this.getCustomName().ifPresent((name) -> stack.set(DataComponentTypes.CUSTOM_NAME, name));
        stack.set(DataComponentTypes.LORE, this.getLore());
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(this.writeUUIDToNBT(new NbtCompound())));
        player.giveItemStack(stack);
    }

    protected abstract Item getItem();

    protected abstract Optional<Text> getCustomName();

    protected abstract LoreComponent getLore();

    protected abstract Pair<ComponentType<T>, T> getComponent(DynamicRegistryManager manager);

    protected final boolean isStack(ItemStack stack) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        if(comp != null) {
            AtomicBoolean match = new AtomicBoolean();
            comp.apply((nbt) -> match.set(this.getUUID().getMostSignificantBits() == nbt.getLong(UUID_MOST, 0L) && this.getUUID().getLeastSignificantBits() == nbt.getLong(UUID_LEAST, 0L)));
            return match.get();
        }
        return false;
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public void end(PlayerEntity player) {
        Inventory inv = player.getInventory();
        int i;
        for(i = 0; i < inv.size() && !this.isStack(inv.getStack(i)); i++);
        if(i < inv.size()) {
            inv.removeStack(i);
        }
        super.end(player);
    }


    @Override
    public boolean applicable(PlayerEntity player) {
        return player.getInventory().getEmptySlot() >= 0;
    }
}
