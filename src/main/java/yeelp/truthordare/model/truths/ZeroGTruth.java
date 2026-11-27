package yeelp.truthordare.model.truths;

import com.google.common.collect.Lists;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import yeelp.truthordare.TruthOrDare;
import yeelp.truthordare.util.Lib;

public final class ZeroGTruth extends AbstractAttributeModifierTruth {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(3, 30);
    private static final String DESC = "You don't experience gravity for %s".formatted(Lib.convertTicksToTime(DURATION));
    private static final Identifier ATTRIBUTE_ID = TruthOrDare.createIdentifier("zero_g_gravity");

    public ZeroGTruth() {
        super(DURATION);
    }

    @Override
    protected Iterable<AbstractAttributeModifierFactory> getAttributeModifierFactories() {
        return Lists.newArrayList(new AbstractAttributeModifierFactory(EntityAttributes.GRAVITY, new EntityAttributeModifier(ATTRIBUTE_ID, -LivingEntity.GRAVITY, Operation.ADD_VALUE)) {
            @Override
            protected boolean requiresUpdate() {
                return true;
            }

            @Override
            protected EntityAttributeModifier tickAttribute(PlayerEntity player, EntityAttributeModifier attribute) {
                return new EntityAttributeModifier(ATTRIBUTE_ID, (!player.isOnGround() || player.isJumping() || player.getVelocity().y > 0 ? -1 : 1) * LivingEntity.GRAVITY, Operation.ADD_VALUE);
            }
        });
    }

    @Override
    public String getName() {
        return "zerog";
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
    public String getDisplayName() {
        return "Zero G";
    }
}
