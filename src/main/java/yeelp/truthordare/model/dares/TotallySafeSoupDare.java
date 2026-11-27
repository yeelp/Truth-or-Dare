package yeelp.truthordare.model.dares;

import com.google.common.collect.Lists;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.SuspiciousStewEffectsComponent;
import net.minecraft.component.type.SuspiciousStewEffectsComponent.StewEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Pair;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.Callback;
import yeelp.truthordare.event.LivingEntityUseItemCallback;
import yeelp.truthordare.util.Lib;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class TotallySafeSoupDare extends AbstractItemDare<SuspiciousStewEffectsComponent> implements LivingEntityUseItemCallback {

    private static final List<RegistryEntry<StatusEffect>> POSSIBLE_EFFECTS = Lists.newArrayList(
            StatusEffects.BAD_OMEN,
            StatusEffects.BLINDNESS,
            StatusEffects.DARKNESS,
            StatusEffects.HUNGER,
            StatusEffects.LEVITATION,
            StatusEffects.MINING_FATIGUE,
            StatusEffects.POISON,
            StatusEffects.SLOW_FALLING,
            StatusEffects.SLOWNESS,
            StatusEffects.UNLUCK,
            StatusEffects.WEAKNESS,
            StatusEffects.WITHER
    );
    private static final int DURATION = Lib.convertSecondsToTicks(10), MIN_EFFECTS = 2, MAX_EFFECTS = 5, MAX_EFFECT_DURATION = SuspiciousStewEffectsComponent.DEFAULT_DURATION * 3;

    public TotallySafeSoupDare() {
        super(DURATION);
    }

    @Override
    protected Item getItem() {
        return Items.SUSPICIOUS_STEW;
    }

    @Override
    protected Optional<Text> getCustomName() {
        return Optional.of(Text.of("Drink Me!"));
    }

    @Override
    protected Optional<LoreComponent> getLore() {
        return Optional.of(new LoreComponent(List.of(Text.of("Drink me to complete the dare!"), Text.of("What could go wrong?"))));
    }

    @Override
    protected Optional<Pair<ComponentType<SuspiciousStewEffectsComponent>, SuspiciousStewEffectsComponent>> getComponent(DynamicRegistryManager manager) {
        Collections.shuffle(POSSIBLE_EFFECTS);
        return Optional.of(new Pair<>(DataComponentTypes.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffectsComponent(POSSIBLE_EFFECTS.stream().limit(Lib.getRNG().nextInt(MIN_EFFECTS, MAX_EFFECTS)).map((effect) -> new StewEffect(effect, Lib.getRNG().nextInt(MAX_EFFECT_DURATION))).toList())));
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "totallysafesoup";
    }

    @Override
    public String getDisplayName() {
        return "Totally Safe™ Soup";
    }

    @Override
    public String getDescription() {
        return "Drink THIS Suspicious Soup.";
    }

    @Override
    public void registerCallbacks() {
        LivingEntityUseItemCallback.EVENT.register(this);
    }

    @Override
    public void accept(LivingEntity livingEntity, ItemStack itemStack) {
        if(Callback.isNonPlayerOrClientSided(livingEntity)) {
            return;
        }
        TODAPI.accessor.getTruthOrDare((PlayerEntity) livingEntity, TotallySafeSoupDare.class).ifPresent((dare) -> {
            if(dare.isStack(itemStack)) {
                dare.markCompleted();
            }
        });
    }
}
