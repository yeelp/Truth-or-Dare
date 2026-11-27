package yeelp.truthordare.model.dares;

import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent.Builder;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.text.Text;
import net.minecraft.util.Pair;
import org.spongepowered.include.com.google.common.collect.Lists;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.ItemBreakCallback;
import yeelp.truthordare.event.PlayerCraftedCallback;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.util.IDimensionVariable;
import yeelp.truthordare.util.Lib;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public abstract class AbstractToolsmithDare extends AbstractItemDare<ItemEnchantmentsComponent> implements PlayerCraftedCallback, ItemBreakCallback, IDimensionVariable {

    private interface INameable {

        String getName();

        default String formatName() {
            return this.getName().toLowerCase().transform((s) -> Character.toTitleCase(s.charAt(0)) + s.substring(1));
        }
    }

    protected enum ToolMaterial implements INameable {
        GOLD,
        WOOD,
        COPPER;

        @Override
        public String getName() {
            return this.name();
        }

        @Override
        public String toString() {
            return this.formatName();
        }
    }

    protected enum ToolType implements INameable {
        SWORD(ItemTags.SWORDS),
        PICKAXE(ItemTags.PICKAXES),
        AXE(ItemTags.AXES),
        SHOVEL(ItemTags.SHOVELS),
        HOE(ItemTags.HOES),
        SPEAR(ItemTags.SPEARS);

        private final TagKey<Item> items;

        ToolType(TagKey<Item> items) {
            this.items = items;
        }

        @Override
        public String getName() {
            return this.name();
        }

        @Override
        public String toString() {
            return this.formatName();
        }

        static Set<ToolType> tools() {
            return EnumSet.complementOf(EnumSet.of(SPEAR, SWORD));
        }
    }

    private static final String MATERIAL_KEY = "material", CRAFTED_KEY = "crafted", TYPE_KEY = "type";
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(8, 30);
    private static final String DISPLAY_NAME = "Toolsmith",
            DESC_TEMPLATE = "Craft and break a %%s %%s within %s".formatted(Lib.convertTicksToTime(DURATION)),
            DISPLAY_TEMPLATE = "%s: %%s".formatted(DISPLAY_NAME),
            BREAK_TEMPLATE = "Break the %s %s",
            CRAFT_TEMPLATE = "Craft a %s %s";
    private static boolean callbackRegistered = false;
    private ToolMaterial material;
    private ToolType type;
    private boolean wasCrafted = false;

    protected abstract ToolMaterial[] getValidToolMaterials();

    protected ToolType[] getValidToolType(ToolMaterial currentMaterial) {
        return ToolType.values();
    }

    protected AbstractToolsmithDare() {
        super(DURATION);
        this.material = Lib.getRandomElementFrom(this.getValidToolMaterials());
        this.type = Lib.getRandomElementFrom(this.getValidToolType(this.material));
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.of(DISPLAY_TEMPLATE.formatted((this.wasCrafted ? BREAK_TEMPLATE : CRAFT_TEMPLATE).formatted(this.material, this.type)));
    }

    @Override
    public String getName() {
        return this.getSpecificDimension().addNameSuffix("toolsmith");
    }

    @Override
    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    @Override
    public String getDescription() {
        return DESC_TEMPLATE.formatted(this.material, this.type);
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        nbt.putByte(MATERIAL_KEY, (byte) this.material.ordinal());
        nbt.putByte(TYPE_KEY, (byte) this.type.ordinal());
        nbt.putBoolean(CRAFTED_KEY, this.wasCrafted);
        return nbt;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.material = nbt.getByte(MATERIAL_KEY).map((b) -> ToolMaterial.values()[b]).orElseGet(() -> Lib.getRandomElementFrom(this.getValidToolMaterials()));
        this.type = nbt.getByte(TYPE_KEY).map((b) -> ToolType.values()[b]).orElseGet(() -> Lib.getRandomElementFrom(ToolType.values()));
        this.wasCrafted = nbt.getBoolean(CRAFTED_KEY, false);
    }

    @Override
    public void apply(PlayerEntity player) {
        //override base behaviour to do nothing
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return this.getSpecificDimension().isInDimension(player);
    }

    @Override
    protected Item getItem() {
        //we don't use base's #apply, so we don't need this.
        return null;
    }

    @Override
    protected Optional<Text> getCustomName() {
        return Optional.empty();
    }

    @Override
    protected Optional<LoreComponent> getLore() {
        return Optional.of(new LoreComponent(List.of(Text.of("Break me to complete the dare!"))));
    }

    @Override
    protected Optional<Pair<ComponentType<ItemEnchantmentsComponent>, ItemEnchantmentsComponent>> getComponent(DynamicRegistryManager manager) {
        Registry<Enchantment> registry = manager.getOrThrow(RegistryKeys.ENCHANTMENT);
        List<Pair<RegistryKey<Enchantment>, Integer>> enchants = Lists.newArrayList();
        switch(this.material) {
            case COPPER:
                if(ToolType.tools().contains(this.type)) {
                    enchants.add(new Pair<>(Enchantments.EFFICIENCY, 4));
                }
                break;
            case GOLD:
                enchants.add(new Pair<>(Enchantments.UNBREAKING, 1));
                break;
        }
        if(type == ToolType.SPEAR) {
            enchants.add(new Pair<>(Enchantments.LUNGE, 1));
        }
        return Optional.of(enchants).filter(Predicate.not(List::isEmpty)).map((l) -> {
            Builder b = new Builder(ItemEnchantmentsComponent.DEFAULT);
            l.forEach((p) -> registry.getOptional(p.getLeft()).ifPresent((r) -> b.add(r, p.getRight())));
            return new Pair<>(DataComponentTypes.ENCHANTMENTS, b.build());
        });
    }

    @Override
    public void registerCallbacks() {
        if(!callbackRegistered) {
            PlayerCraftedCallback.EVENT.register(this);
            ItemBreakCallback.EVENT.register(this);
        }
        callbackRegistered = true;
    }

    @Override
    public void accept(PlayerEntity player, ItemStack itemStack) {
        if(player == null || player.getEntityWorld().isClient()) {
            return;
        }
        for(ITruthOrDare tod : TODAPI.accessor.getPlayerTruthOrDareEffectState(player)) {
            if(tod instanceof AbstractToolsmithDare dare) {
                //check damage is zero to avoid the break callback being confused for the craft callback
                if(dare.wasCrafted && dare.isStack(itemStack)) {
                    dare.markCompleted();
                }
                else if(itemStack.getDamage() == 0 && itemStack.isIn(dare.type.items) && itemStack.getRegistryEntry().getIdAsString().contains(dare.material.name().toLowerCase())) {
                    dare.wasCrafted = true;
                    dare.alterStack(itemStack, player.getRegistryManager());
                }
            }
        }
    }
}
