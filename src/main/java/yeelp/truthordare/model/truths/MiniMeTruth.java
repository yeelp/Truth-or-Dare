package yeelp.truthordare.model.truths;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.spongepowered.include.com.google.common.collect.Lists;
import yeelp.truthordare.TruthOrDare;
import yeelp.truthordare.model.truths.AbstractAttributeModifierTruth.AbstractAttributeModifierFactory.StaticAttributeModifierFactory;
import yeelp.truthordare.util.Lib;

import java.util.Iterator;
import java.util.List;

public final class MiniMeTruth extends AbstractAttributeModifierTruth {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(3, 30);
    private static final String DESC = "You become half size for %s.".formatted(Lib.convertTicksToTime(DURATION));
    private static final List<AbstractAttributeModifierFactory> FACTORIES = Lists.newArrayList();
    private static final List<String> MODIFIER_IDS = Lists.newArrayList();
    private static final List<RegistryEntry<EntityAttribute>> ATTRIBUTES = Lists.newArrayList();
    private static final double JUMP_MODIFIER = -0.35;

    static {
        ATTRIBUTES.add(EntityAttributes.SCALE);
        ATTRIBUTES.add(EntityAttributes.BLOCK_INTERACTION_RANGE);
        ATTRIBUTES.add(EntityAttributes.ENTITY_INTERACTION_RANGE);
        ATTRIBUTES.add(EntityAttributes.MOVEMENT_SPEED);
        ATTRIBUTES.add(EntityAttributes.STEP_HEIGHT);
        ATTRIBUTES.add(EntityAttributes.ATTACK_DAMAGE);
        ATTRIBUTES.add(EntityAttributes.BLOCK_BREAK_SPEED);
        MODIFIER_IDS.add(createModifierIdString("scale"));
        MODIFIER_IDS.add(createModifierIdString("block_range"));
        MODIFIER_IDS.add(createModifierIdString("entity_range"));
        MODIFIER_IDS.add(createModifierIdString("movement"));
        MODIFIER_IDS.add(createModifierIdString("step_height"));
        MODIFIER_IDS.add(createModifierIdString("attack"));
        MODIFIER_IDS.add(createModifierIdString("mining_speed"));

        Iterator<String> ids = MODIFIER_IDS.iterator();
        Iterator<RegistryEntry<EntityAttribute>> attributes = ATTRIBUTES.iterator();
        while(ids.hasNext()) {
            FACTORIES.add(new AttributeHalvingFactory(attributes.next(), TruthOrDare.createIdentifier(ids.next())));
        }
        FACTORIES.add(new StaticAttributeModifierFactory(EntityAttributes.JUMP_STRENGTH, new EntityAttributeModifier(TruthOrDare.createIdentifier(createModifierIdString("jump")), JUMP_MODIFIER, Operation.ADD_MULTIPLIED_BASE)));
    }

    private static String createModifierIdString(String s) {
        return "mini_me_"+s;
    }

    public MiniMeTruth() {
        super(DURATION);
    }

    @Override
    protected Iterable<AbstractAttributeModifierFactory> getAttributeModifierFactories() {
        return FACTORIES;
    }

    @Override
    public String getName() {
        return "minime";
    }

    @Override
    public String getDisplayName() {
        return "Mini Me";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    private static final class AttributeHalvingFactory extends AbstractAttributeModifierFactory {

        AttributeHalvingFactory(RegistryEntry<EntityAttribute> attribute, Identifier modifierId) {
            super(attribute, new EntityAttributeModifier(modifierId, -0.5, Operation.ADD_MULTIPLIED_BASE));
        }

        @Override
        protected boolean requiresUpdate() {
            return false;
        }

        @Override
        protected EntityAttributeModifier tickAttribute(PlayerEntity player, EntityAttributeModifier attribute) {
            return attribute;
        }
    }
}
