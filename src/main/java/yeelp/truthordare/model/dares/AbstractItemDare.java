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
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public abstract class AbstractItemDare<T> extends AbstractDare {
    private static final String UUID_LEAST = "UUIDLeast", UUID_MOST = "UUIDMost";
    private UUID uuid;

    protected AbstractItemDare(int duration) {
        super(duration);
        this.uuid = UUID.randomUUID();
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

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        return this.writeUUIDToNBT(nbt);
    }

    private NbtCompound writeUUIDToNBT(NbtCompound nbt) {
        nbt.putLong(UUID_LEAST, this.uuid.getLeastSignificantBits());
        nbt.putLong(UUID_MOST, this.uuid.getMostSignificantBits());
        return nbt;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.uuid = new UUID(nbt.getLong(UUID_MOST, 0L), nbt.getLong(UUID_LEAST, 0L));
    }

    protected final boolean isStack(ItemStack stack) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        if(comp != null) {
            AtomicBoolean match = new AtomicBoolean();
            comp.apply((nbt) -> match.set(this.uuid.getMostSignificantBits() == nbt.getLong(UUID_MOST, 0L) && this.uuid.getLeastSignificantBits() == nbt.getLong(UUID_LEAST, 0L)));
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
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        //nothing
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return player.getInventory().getEmptySlot() >= 0;
    }
}
