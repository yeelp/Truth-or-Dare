package yeelp.truthordare.model.truths;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.include.com.google.common.collect.Lists;
import yeelp.truthordare.TruthOrDare;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.BlockBreakCallback;
import yeelp.truthordare.event.Callback;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.TODDamageSources;

import java.util.List;

public final class TradeOffTruth extends AbstractAttributeModifierTruth implements BlockBreakCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(3);
    private static final double BLOCK_BREAK_BOOST = 5;
    private static final double MINING_EFFICIENCY = 5;
    private static final double SUBMERGED_BOOST = 4;
    private static final String DESC = "For %s, you break blocks much faster, but lose health equal to its hardness. You can't break blocks whose hardness exceeds your health.".formatted(Lib.convertTicksToTime(DURATION));
    private static final Object2DoubleMap<Pair<Identifier, RegistryEntry<EntityAttribute>>> MODIFIERS = Object2DoubleMap.ofEntries(
            Object2DoubleMap.entry(new Pair<>(TruthOrDare.createIdentifier("trade_off_block_break_boost"), EntityAttributes.BLOCK_BREAK_SPEED), BLOCK_BREAK_BOOST),
            Object2DoubleMap.entry(new Pair<>(TruthOrDare.createIdentifier("trade_off_block_mining_efficiency"), EntityAttributes.MINING_EFFICIENCY), MINING_EFFICIENCY),
            Object2DoubleMap.entry(new Pair<>(TruthOrDare.createIdentifier("trade_off_block_submerged_mining_speed"), EntityAttributes.SUBMERGED_MINING_SPEED), SUBMERGED_BOOST));
    private final List<AbstractAttributeModifierFactory> factories;
    private boolean canBreak = true;

    public TradeOffTruth() {
        super(DURATION);
        this.factories = MODIFIERS.keySet().stream().collect(Lists::newArrayList, (l, p) -> l.add(new StateBasedAttributeModifierFactory(p.getRight(), MODIFIERS.getDouble(p), p.getLeft())), List::addAll);
    }

    @Override
    protected Iterable<AbstractAttributeModifierFactory> getAttributeModifierFactories() {
        return this.factories;
    }

    @Override
    public String getName() {
        return "tradeoff";
    }

    @Override
    public String getDisplayName() {
        return "Trade Off";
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
        BlockBreakCallback.EVENT.register(this);
    }

    @Override
    public void onBlockBreak(World world, PlayerEntity player, BlockPos pos, BlockState state) {
        if(Callback.isNonPlayerOrClientSided(player)) {
            return;
        }
        TODAPI.accessor.getTruthOrDare(player, TradeOffTruth.class).ifPresent((truth) -> {
            //use lost dare damage source to bypass hurt invincibility
            player.damage(PlayerUtils.getServerWorldFromPlayer(player), TODDamageSources.lostDare(player.getRegistryManager()), state.getBlock().getHardness());
        });
    }

    public static void processBlockBreaking(int entityId, ServerWorld world, BlockPos pos) {
        Entity entity = world.getEntityById(entityId);
        if(entity instanceof PlayerEntity player) {
            TODAPI.accessor.getTruthOrDare(player, TradeOffTruth.class).ifPresent((truth) -> truth.canBreak = player.getHealth() > world.getBlockState(pos).getBlock().getHardness());
        }
    }

    private final class StateBasedAttributeModifierFactory extends AbstractAttributeModifierFactory {
        private final double modifier;
        StateBasedAttributeModifierFactory(RegistryEntry<EntityAttribute> attribute, double modifier, Identifier id) {
            super(attribute, new EntityAttributeModifier(id, modifier, Operation.ADD_VALUE));
            this.modifier = modifier;
        }

        @Override
        protected boolean requiresUpdate() {
            return true;
        }

        @Override
        protected EntityAttributeModifier tickAttribute(PlayerEntity player, EntityAttributeModifier attribute) {
            if(TradeOffTruth.this.canBreak == (attribute.value() == this.modifier)) {
                return attribute;
            }
            return new EntityAttributeModifier(attribute.id(), (TradeOffTruth.this.canBreak ? 1 : -10) * this.modifier, Operation.ADD_VALUE);
        }
    }
}
