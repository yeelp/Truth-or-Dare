package yeelp.truthordare.model.dares;

import com.google.common.collect.Iterators;
import com.google.common.collect.Sets;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;

import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public final class ArmorUpDare extends AbstractDare {

    private static final int DURATION = Lib.convertMinutesToTicks(4);
    private static final String DISPLAY_NAME = "Armor Up",
            DESC_TEMPLATE = "Equip full %%s armor in %s.".formatted(Lib.convertTicksToTime(DURATION)),
            DISPLAY_TEMPLATE = "%s: Get full %%s armor".formatted(DISPLAY_NAME),
            OPTION_KEY = "option";
    private ArmorOption option;

    public ArmorUpDare() {
        super(DURATION);
        this.option = ArmorOption.values()[Lib.getRNG().nextInt(ArmorOption.values().length)];
    }

    private enum ArmorOption implements Predicate<ItemStack> {
        LEATHER("Leather", Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS),
        GOLD("Gold", Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);

        private final String name;
        private final Set<Item> items;

        ArmorOption(String name, Item... armorItems) {
            this.name = name;
            this.items = Sets.newHashSet(armorItems);
        }

        String getName() {
            return this.name;
        }

        NbtByte writeToNbt() {
            return NbtByte.of((byte) this.ordinal());
        }

        @Override
        public boolean test(ItemStack itemStack) {
            return this.items.contains(itemStack.getItem());
        }
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        nbt.put(OPTION_KEY, this.option.writeToNbt());
        return nbt;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.option = ArmorOption.values()[nbt.getByte(OPTION_KEY, (byte) 0)];
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        //noinspection DataFlowIssue
        if(Iterators.all(PlayerUtils.getArmorIterator(player), this.option::test)) {
            this.markCompleted();
        }
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.of(DISPLAY_TEMPLATE.formatted(this.option.getName()));
    }

    @Override
    public String getName() {
        return "armorup";
    }

    @Override
    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    @Override
    public String getDescription() {
        return DESC_TEMPLATE.formatted(this.option.getName());
    }

    @Override
    public void registerCallbacks() {
        //nothing
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        //ItemStacks aren't null under normal conditions.
        //noinspection DataFlowIssue
        return !PlayerUtils.isPlayerInDimension(player, World.END) && Iterators.any(PlayerUtils.getArmorIterator(player), ItemStack::isEmpty);
    }

}
