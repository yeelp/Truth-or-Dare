package yeelp.truthordare.model.truths;

import com.google.common.collect.Lists;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import yeelp.truthordare.TruthOrDare;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.BlockInteractCallback;
import yeelp.truthordare.event.ItemUseCallbacks.Pre;
import yeelp.truthordare.model.IClientSideSyncable;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;

import java.util.List;

public final class CanYouDigItTruth extends AbstractAttributeModifierTruth implements IClientSideSyncable, Pre, BlockInteractCallback {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(3, 45);
    private static final String DESC = "For %s, you can only use shovels to hurt mobs, break, place or interact with blocks (except crafting tables).".formatted(Lib.convertTicksToTime(DURATION));
    private static final List<AbstractAttributeModifierFactory> FACTORIES = Lists.newArrayList();

    static {
        FACTORIES.add(new ShovelAttributeFactory(EntityAttributes.ATTACK_DAMAGE, TruthOrDare.createIdentifier("can_you_dig_it_attack_damage")));
        FACTORIES.add(new ShovelAttributeFactory(EntityAttributes.BLOCK_BREAK_SPEED, TruthOrDare.createIdentifier("can_you_dig_it_break_speed")));
    }

    public CanYouDigItTruth() {
        super(DURATION);
    }

    @Override
    protected Iterable<AbstractAttributeModifierFactory> getAttributeModifierFactories() {
        return FACTORIES;
    }

    @Override
    public String getName() {
        return "canyoudigit";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    @Override
    public void registerCallbacks() {
        super.registerCallbacks();
        Pre.EVENT.register(this);
        BlockInteractCallback.EVENT.register(this);
    }

    @Override
    public String getDisplayName() {
        return "Can You Dig It";
    }

    @Override
    public boolean onItemUsePre(Side side, PlayerEntity player, World world, ItemStack stack, Hand hand) {
        if(stack.getItem() == Items.CRAFTING_TABLE) {
            return false;
        }
        return (side == Side.CLIENT ? this.isAffectedClient(player) : TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.CAN_YOU_DIG_IT)) && !stack.isIn(ItemTags.SHOVELS);
    }

    @Override
    public ActionResult apply(ActionResult actionResult, PlayerEntity player, BlockState state) {
        if(state.getBlock().equals(Blocks.CRAFTING_TABLE)) {
            return actionResult;
        }
        if(TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.CAN_YOU_DIG_IT) && !player.getMainHandStack().isIn(ItemTags.SHOVELS)) {
            return ActionResult.PASS;
        }
        return actionResult;
    }

    @Override
    public int priority() {
        return 5;
    }

    @Override
    public TruthOrDareRegistryEntry getRegistryEntry() {
        return TruthsAndDares.CAN_YOU_DIG_IT;
    }

    private static final class ShovelAttributeFactory extends AbstractAttributeModifierFactory {
        ShovelAttributeFactory(RegistryEntry<EntityAttribute> attribute, Identifier id) {
            super(attribute, new EntityAttributeModifier(id, -1.0, Operation.ADD_MULTIPLIED_TOTAL));
        }

        @Override
        protected boolean requiresUpdate() {
            return true;
        }

        @Override
        protected EntityAttributeModifier tickAttribute(PlayerEntity player, EntityAttributeModifier attribute) {
            if((attribute.value() == 0) == (player.getMainHandStack().isIn(ItemTags.SHOVELS))) {
                return attribute;
            }
            return new EntityAttributeModifier(attribute.id(), -attribute.value() - 1, Operation.ADD_MULTIPLIED_TOTAL);
        }
    }
}
