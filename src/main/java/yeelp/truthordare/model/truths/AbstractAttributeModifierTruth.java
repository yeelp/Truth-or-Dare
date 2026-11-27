package yeelp.truthordare.model.truths;

import com.google.common.collect.Lists;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.CopyFrom;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import yeelp.truthordare.api.TODAPI;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

public abstract class AbstractAttributeModifierTruth extends AbstractTruth {

    private List<AbstractAttributeModifierFactory> factories;

    protected AbstractAttributeModifierTruth(int duration) {
        super(duration);
    }

    @Override
    public void registerCallbacks() {
        ServerPlayerEvents.COPY_FROM.register(new AttributeCopyFromListener(this.getClass()));
    }

    @Override
    public void apply(PlayerEntity player) {
        super.apply(player);
        this.forEachAttribute(player, (instance, factory) -> {
            if(instance.hasModifier(factory.getInitialModifier().id())) {
                instance.removeModifier(factory.getID());
            }
            instance.addPersistentModifier(factory.getInitialModifier());
        });
    }

    @Override
    public void end(PlayerEntity player) {
        super.end(player);
        this.forEachAttribute(player, (instance, factory) -> instance.removeModifier(factory.getID()));
    }

    private void forEachAttribute(PlayerEntity player, BiConsumer<EntityAttributeInstance, AbstractAttributeModifierFactory> action) {
        AttributeContainer container = player.getAttributes();
        this.getFactories().forEach((factory) -> action.accept(Objects.requireNonNull(container.getCustomInstance(factory.getAttribute())), factory));
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        super.tickAdditionalEffectLogic(player);
        this.getFactories().forEach((factory) -> {
            if(!factory.requiresUpdate()) {
                return;
            }
            EntityAttributeInstance instance = player.getAttributeInstance(factory.getAttribute());
            EntityAttributeModifier mod = Objects.requireNonNull(instance).getModifier(factory.getID());
            if(mod == null) {
                instance.addPersistentModifier(factory.getInitialModifier());
                return;
            }
            instance.removeModifier(mod.id());
            instance.addPersistentModifier(factory.tickAttribute(player, mod));
        });
    }

    protected abstract Iterable<AbstractAttributeModifierFactory> getAttributeModifierFactories();

    private List<AbstractAttributeModifierFactory> getFactories() {
        return this.factories == null ? this.factories = Lists.newArrayList(this.getAttributeModifierFactories()) : this.factories;
    }

    protected record AttributeCopyFromListener(Class<? extends AbstractAttributeModifierTruth> clazz) implements CopyFrom {
        @Override
        public void copyFromPlayer(@NotNull ServerPlayerEntity oldPlayer, @NotNull ServerPlayerEntity newPlayer, boolean alive) {
            TODAPI.accessor.getTruthOrDare(oldPlayer, this.clazz()).ifPresent((truth) -> {
                AttributeContainer oldContainer = oldPlayer.getAttributes();
                AttributeContainer newContainer = newPlayer.getAttributes();
                ((AbstractAttributeModifierTruth) truth).getFactories().forEach((factory) -> {
                    EntityAttributeInstance newInstance = Objects.requireNonNull(newContainer.getCustomInstance(factory.getAttribute()));
                    EntityAttributeInstance oldInstance = Objects.requireNonNull(oldContainer.getCustomInstance(factory.getAttribute()));
                    EntityAttributeModifier mod = Objects.requireNonNull(oldInstance).getModifier(factory.getID());
                    if(mod != null) {
                        newInstance.addPersistentModifier(mod);
                    }
                });
            });
        }
    }

    protected abstract static class AbstractAttributeModifierFactory {
        protected final EntityAttributeModifier initial;
        protected final RegistryEntry<EntityAttribute> attribute;

        protected AbstractAttributeModifierFactory(RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier initial) {
            this.initial = initial;
            this.attribute = attribute;
        }

        protected abstract boolean requiresUpdate();

        protected abstract EntityAttributeModifier tickAttribute(PlayerEntity player, EntityAttributeModifier attribute);

        protected final Identifier getID() {
            return this.initial.id();
        }

        protected final RegistryEntry<EntityAttribute> getAttribute() {
            return this.attribute;
        }

        protected final EntityAttributeModifier getInitialModifier() {
            return this.initial;
        }

        protected static final class StaticAttributeModifierFactory extends AbstractAttributeModifierFactory {
            public StaticAttributeModifierFactory(RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier initial) {
                super(attribute, initial);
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
}
