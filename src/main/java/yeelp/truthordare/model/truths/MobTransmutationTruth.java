package yeelp.truthordare.model.truths;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.CommandBlockBlockEntity.Type;
import net.minecraft.block.spawner.MobSpawnerEntry;
import net.minecraft.block.spawner.MobSpawnerEntry.CustomSpawnRules;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.ZombieNautilusEntity;
import net.minecraft.entity.mob.ZombieVillagerEntity;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.passive.FoxEntity.Variant;
import net.minecraft.entity.passive.PandaEntity.Gene;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.VehicleEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.registry.entry.LazyRegistryEntryReference;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.storage.NbtReadView;
import net.minecraft.storage.NbtWriteView;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.collection.WeightedPool;
import net.minecraft.util.dynamic.Range;
import net.minecraft.village.VillagerData;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import yeelp.truthordare.TODLogger;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityHurtCallback;
import yeelp.truthordare.mixin.EntityASMMixin;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.TODDamageSources;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class MobTransmutationTruth extends AbstractTruth implements LivingEntityHurtCallback {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(2, 30);
    private static final String DESC = "For %s, any entity you hit (but don't kill) turns into a different entity".formatted(Lib.convertTicksToTime(DURATION));
    private static final Set<EntityType<?>> VALID_MOBS = Sets.newHashSet();
    private static final Set<UUID> IGNORE_LIST = Sets.newHashSet();
    private static final Set<AbstractDataPreserver<? extends LivingEntity, ?>> PRESERVERS = Sets.newHashSet();
    private static final Set<AbstractDataSetter<? extends Entity>> SETTERS = Sets.newHashSet();

    private record PreservedData(Consumer<WriteView> writer) {
        public void inject(WriteView writeView) {
            this.writer.accept(writeView);
        }
    }

    private static abstract class AbstractDataPreserver<T extends LivingEntity, D> {
        private final Class<T> clazz;
        protected AbstractDataPreserver(Class<T> clazz) {
            this.clazz = clazz;
        }

        protected abstract @Nullable D extract(T t, WriteView writeView, WrapperLookup lookup);

        protected abstract void inject(@Nullable D data, WriteView writeView, WrapperLookup lookup);

        public PreservedData preserveDataFrom(Entity e, NbtWriteView writeView) {
            return new PreservedData((writer) -> this.inject(this.extract(this.clazz.cast(e), writeView, e.getRegistryManager()), writer, e.getRegistryManager()));
        }

        public boolean canPreserveData(Entity e) {
            return this.clazz.isAssignableFrom(e.getClass());
        }
    }

    private static final class IntDataPreserver<T extends LivingEntity> extends AbstractDataPreserver<T, Integer> {
        private final String key;
        IntDataPreserver(Class<T> clazz, String key) {
            super(clazz);
            this.key = key;
        }

        @Override
        protected @NonNull Integer extract(T t, WriteView writeView, WrapperLookup lookup) {
            return ((NbtWriteView) writeView).getNbt().getInt(this.key, 0);
        }

        @Override
        protected void inject(@Nullable Integer data, WriteView writeView, WrapperLookup lookup) {
            if(data != null) {
                writeView.putInt(this.key, data);
            }
        }
    }

    private static abstract class AbstractVariantPreserver<T extends LivingEntity, D, P> extends AbstractDataPreserver<T, NbtWriteView> {
        ComponentType<D> type;
        protected AbstractVariantPreserver(Class<T> clazz, ComponentType<D> type) {
            super(clazz);
            this.type = type;
        }

        @Override
        protected final @Nullable NbtWriteView extract(T t, WriteView writeView, WrapperLookup lookup) {
            D data = t.get(this.type);
            if(data == null) {
                TODLogger.getInstance().err("Variant data doesn't exist for "+t.getClass().getSimpleName());
                return null;
            }
            NbtWriteView view = null;
            Optional<P> processed = this.processData(data, lookup);
            if(processed.isPresent()) {
               view = NbtWriteView.create(TODLogger.getInstance().getErrorReporter());
               this.writeData(view, processed.get());
            }
            return view;
        }

        @Override
        protected final void inject(@Nullable NbtWriteView data, WriteView writeView, WrapperLookup lookup) {
            if(data != null) {
                this.readData(NbtReadView.create(TODLogger.getInstance().getErrorReporter(), lookup, data.getNbt())).ifPresent((d) -> this.writeData(writeView, d));
            }
        }

        protected abstract Optional<P> processData(D data, WrapperLookup lookup);

        protected abstract Optional<P> readData(ReadView view);

        protected abstract void writeData(WriteView view, P processedData);

    }

    private static abstract class RegistryEntryVariantPreserver<T extends LivingEntity, Key, Wrapper> extends AbstractVariantPreserver<T, Wrapper, RegistryEntry<Key>> {
        private final RegistryKey<Registry<Key>> registryKey;
        protected RegistryEntryVariantPreserver(Class<T> clazz, ComponentType<Wrapper> type, RegistryKey<Registry<Key>> registryKey) {
            super(clazz, type);
            this.registryKey = registryKey;
            this.type = type;
        }

        @Override
        protected Optional<RegistryEntry<Key>> readData(ReadView view) {
            return Variants.fromData(view, this.registryKey);
        }

        @Override
        protected void writeData(WriteView view, RegistryEntry<Key> processedData) {
            Variants.writeData(view, processedData);
        }
    }

    private static final class BasicVariantPreserver<T extends LivingEntity, Key> extends RegistryEntryVariantPreserver<T, Key, RegistryEntry<Key>> {
        BasicVariantPreserver(Class<T> clazz, ComponentType<RegistryEntry<Key>> key, RegistryKey<Registry<Key>> registryKey) {
            super(clazz, key, registryKey);
        }

        @Override
        protected Optional<RegistryEntry<Key>> processData(RegistryEntry<Key> w, WrapperLookup lookup) {
            return Optional.of(w);
        }
    }

    private static final class LazyVariantPreserver<T extends LivingEntity, Key> extends RegistryEntryVariantPreserver<T, Key, LazyRegistryEntryReference<Key>> {
        LazyVariantPreserver(Class<T> clazz, ComponentType<LazyRegistryEntryReference<Key>> type, RegistryKey<Registry<Key>> registryKey) {
            super(clazz, type, registryKey);
        }

        @Override
        protected Optional<RegistryEntry<Key>> processData(LazyRegistryEntryReference<Key> w, WrapperLookup lookup) {
            return w.resolveEntry(lookup);
        }
    }

    private static final class EnumVariantPreserver<T extends LivingEntity, E extends Enum<E> & StringIdentifiable> extends AbstractVariantPreserver<T, E, E> {
        private final Codec<E> codec;
        private final E defaultValue;
        private final String key;
        EnumVariantPreserver(Class<T> clazz, ComponentType<E> type, String key, Codec<E> codec, E defaultValue) {
            super(clazz, type);
            this.key = key;
            this.codec = codec;
            this.defaultValue = defaultValue;
        }

        @Override
        protected Optional<E> processData(E data, WrapperLookup lookup) {
            return Optional.of(data);
        }

        @Override
        protected Optional<E> readData(ReadView view) {
            return Optional.of(view.read(this.key, this.codec).orElse(this.defaultValue));
        }

        @Override
        protected void writeData(WriteView view, E processedData) {
            view.put(this.key, this.codec, processedData);
        }
    }

    private static abstract class AbstractDataSetter<T extends Entity> {
        private final Class<T> clazz;
        protected AbstractDataSetter(Class<T> clazz) {
            this.clazz = clazz;
        }

        public final void setDataFrom(Entity original, Entity transmuted, WriteView view) {
            this.setData(original, this.clazz.cast(transmuted), view);
        }

        protected abstract void setData(Entity original, T transmuted, WriteView view);

        public boolean canSetData(Entity e) {
            return clazz.isAssignableFrom(e.getClass());
        }
    }

    static {
        VALID_MOBS.add(EntityType.ACACIA_BOAT);
        VALID_MOBS.add(EntityType.ACACIA_CHEST_BOAT);
        VALID_MOBS.add(EntityType.ALLAY);
        VALID_MOBS.add(EntityType.ARMADILLO);
        VALID_MOBS.add(EntityType.AXOLOTL);
        VALID_MOBS.add(EntityType.BAMBOO_RAFT);
        VALID_MOBS.add(EntityType.BAMBOO_CHEST_RAFT);
        VALID_MOBS.add(EntityType.BAT);
        VALID_MOBS.add(EntityType.BEE);
        VALID_MOBS.add(EntityType.BLAZE);
        VALID_MOBS.add(EntityType.BOGGED);
        VALID_MOBS.add(EntityType.BREEZE);
        VALID_MOBS.add(EntityType.CAMEL);
        VALID_MOBS.add(EntityType.CAMEL_HUSK);
        VALID_MOBS.add(EntityType.CAT);
        VALID_MOBS.add(EntityType.CAVE_SPIDER);
        VALID_MOBS.add(EntityType.CHERRY_BOAT);
        VALID_MOBS.add(EntityType.CHERRY_CHEST_BOAT);
        VALID_MOBS.add(EntityType.CHEST_MINECART);
        VALID_MOBS.add(EntityType.CHICKEN);
        VALID_MOBS.add(EntityType.COD);
        VALID_MOBS.add(EntityType.COPPER_GOLEM);
        VALID_MOBS.add(EntityType.COW);
        VALID_MOBS.add(EntityType.COMMAND_BLOCK_MINECART);
        VALID_MOBS.add(EntityType.CREAKING);
        VALID_MOBS.add(EntityType.CREEPER);
        VALID_MOBS.add(EntityType.DARK_OAK_BOAT);
        VALID_MOBS.add(EntityType.DARK_OAK_CHEST_BOAT);
        VALID_MOBS.add(EntityType.DOLPHIN);
        VALID_MOBS.add(EntityType.DONKEY);
        VALID_MOBS.add(EntityType.DROWNED);
        VALID_MOBS.add(EntityType.ENDERMAN);
        VALID_MOBS.add(EntityType.ENDERMITE);
        VALID_MOBS.add(EntityType.ELDER_GUARDIAN);
        VALID_MOBS.add(EntityType.EVOKER);
        VALID_MOBS.add(EntityType.FOX);
        VALID_MOBS.add(EntityType.FROG);
        VALID_MOBS.add(EntityType.FURNACE_MINECART);
        VALID_MOBS.add(EntityType.GHAST);
        VALID_MOBS.add(EntityType.GLOW_SQUID);
        VALID_MOBS.add(EntityType.GIANT);
        VALID_MOBS.add(EntityType.GOAT);
        VALID_MOBS.add(EntityType.HAPPY_GHAST);
        VALID_MOBS.add(EntityType.HOGLIN);
        VALID_MOBS.add(EntityType.HOPPER_MINECART);
        VALID_MOBS.add(EntityType.HORSE);
        VALID_MOBS.add(EntityType.HUSK);
        VALID_MOBS.add(EntityType.ILLUSIONER);
        VALID_MOBS.add(EntityType.IRON_GOLEM);
        VALID_MOBS.add(EntityType.JUNGLE_BOAT);
        VALID_MOBS.add(EntityType.JUNGLE_CHEST_BOAT);
        VALID_MOBS.add(EntityType.LLAMA);
        VALID_MOBS.add(EntityType.MAGMA_CUBE);
        VALID_MOBS.add(EntityType.MANGROVE_BOAT);
        VALID_MOBS.add(EntityType.MANGROVE_CHEST_BOAT);
        VALID_MOBS.add(EntityType.MINECART);
        VALID_MOBS.add(EntityType.MOOSHROOM);
        VALID_MOBS.add(EntityType.MULE);
        VALID_MOBS.add(EntityType.NAUTILUS);
        VALID_MOBS.add(EntityType.OAK_BOAT);
        VALID_MOBS.add(EntityType.OAK_CHEST_BOAT);
        VALID_MOBS.add(EntityType.OCELOT);
        VALID_MOBS.add(EntityType.PALE_OAK_BOAT);
        VALID_MOBS.add(EntityType.PALE_OAK_CHEST_BOAT);
        VALID_MOBS.add(EntityType.PANDA);
        VALID_MOBS.add(EntityType.PARCHED);
        VALID_MOBS.add(EntityType.PARROT);
        VALID_MOBS.add(EntityType.PHANTOM);
        VALID_MOBS.add(EntityType.PIG);
        VALID_MOBS.add(EntityType.PIGLIN_BRUTE);
        VALID_MOBS.add(EntityType.PIGLIN);
        VALID_MOBS.add(EntityType.PILLAGER);
        VALID_MOBS.add(EntityType.PLAYER);
        VALID_MOBS.add(EntityType.POLAR_BEAR);
        VALID_MOBS.add(EntityType.PUFFERFISH);
        VALID_MOBS.add(EntityType.RABBIT);
        VALID_MOBS.add(EntityType.RAVAGER);
        VALID_MOBS.add(EntityType.SALMON);
        VALID_MOBS.add(EntityType.SHEEP);
        VALID_MOBS.add(EntityType.SHULKER);
        VALID_MOBS.add(EntityType.SILVERFISH);
        VALID_MOBS.add(EntityType.SKELETON);
        VALID_MOBS.add(EntityType.SKELETON_HORSE);
        VALID_MOBS.add(EntityType.SLIME);
        VALID_MOBS.add(EntityType.SNIFFER);
        VALID_MOBS.add(EntityType.SNOW_GOLEM);
        VALID_MOBS.add(EntityType.SPAWNER_MINECART);
        VALID_MOBS.add(EntityType.SPIDER);
        VALID_MOBS.add(EntityType.SPRUCE_BOAT);
        VALID_MOBS.add(EntityType.SPRUCE_CHEST_BOAT);
        VALID_MOBS.add(EntityType.SQUID);
        VALID_MOBS.add(EntityType.STRAY);
        VALID_MOBS.add(EntityType.STRIDER);
        VALID_MOBS.add(EntityType.TADPOLE);
        VALID_MOBS.add(EntityType.TNT_MINECART);
        VALID_MOBS.add(EntityType.TURTLE);
        VALID_MOBS.add(EntityType.TRADER_LLAMA);
        VALID_MOBS.add(EntityType.TROPICAL_FISH);
        VALID_MOBS.add(EntityType.VEX);
        VALID_MOBS.add(EntityType.VILLAGER);
        VALID_MOBS.add(EntityType.VINDICATOR);
        VALID_MOBS.add(EntityType.WANDERING_TRADER);
        VALID_MOBS.add(EntityType.WARDEN);
        VALID_MOBS.add(EntityType.WITCH);
        VALID_MOBS.add(EntityType.WITHER);
        VALID_MOBS.add(EntityType.WITHER_SKELETON);
        VALID_MOBS.add(EntityType.WOLF);
        VALID_MOBS.add(EntityType.ZOGLIN);
        VALID_MOBS.add(EntityType.ZOMBIE);
        VALID_MOBS.add(EntityType.ZOMBIE_HORSE);
        VALID_MOBS.add(EntityType.ZOMBIE_NAUTILUS);
        VALID_MOBS.add(EntityType.ZOMBIE_VILLAGER);
        VALID_MOBS.add(EntityType.ZOMBIFIED_PIGLIN);

        PRESERVERS.add(new IntDataPreserver<>(SlimeEntity.class, "Size"));
        PRESERVERS.add(new IntDataPreserver<>(HorseEntity.class, "Variant"));
        PRESERVERS.add(new IntDataPreserver<>(LlamaEntity.class, "Strength"));
        PRESERVERS.add(new BasicVariantPreserver<>(WolfEntity.class, DataComponentTypes.WOLF_VARIANT, RegistryKeys.WOLF_VARIANT));
        PRESERVERS.add(new BasicVariantPreserver<>(CatEntity.class, DataComponentTypes.CAT_VARIANT, RegistryKeys.CAT_VARIANT));
        PRESERVERS.add(new BasicVariantPreserver<>(CowEntity.class, DataComponentTypes.COW_VARIANT, RegistryKeys.COW_VARIANT));
        PRESERVERS.add(new BasicVariantPreserver<>(PigEntity.class, DataComponentTypes.PIG_VARIANT, RegistryKeys.PIG_VARIANT));
        PRESERVERS.add(new BasicVariantPreserver<>(FrogEntity.class, DataComponentTypes.FROG_VARIANT, RegistryKeys.FROG_VARIANT));
        PRESERVERS.add(new BasicVariantPreserver<>(VillagerEntity.class, DataComponentTypes.VILLAGER_VARIANT, RegistryKeys.VILLAGER_TYPE));
        PRESERVERS.add(new LazyVariantPreserver<>(ChickenEntity.class, DataComponentTypes.CHICKEN_VARIANT, RegistryKeys.CHICKEN_VARIANT));
        PRESERVERS.add(new LazyVariantPreserver<>(ZombieNautilusEntity.class, DataComponentTypes.ZOMBIE_NAUTILUS_VARIANT, RegistryKeys.ZOMBIE_NAUTILUS_VARIANT));
        PRESERVERS.add(new EnumVariantPreserver<>(FoxEntity.class, DataComponentTypes.FOX_VARIANT, "Type", Variant.CODEC, Variant.DEFAULT));
        PRESERVERS.add(new EnumVariantPreserver<>(SalmonEntity.class, DataComponentTypes.SALMON_SIZE, "type", SalmonEntity.Variant.CODEC, SalmonEntity.Variant.DEFAULT));
        addDeprecatedVariantPreserversWithIndexCodecs();
        PRESERVERS.add(new AbstractDataPreserver<TropicalFishEntity, TropicalFishEntity.Variant>(TropicalFishEntity.class) {
            @Override
            protected @NotNull TropicalFishEntity.Variant extract(TropicalFishEntity tropicalFishEntity, WriteView writeView, WrapperLookup lookup) {
                return new TropicalFishEntity.Variant(tropicalFishEntity.getVariety(), tropicalFishEntity.getBaseColor(), tropicalFishEntity.getPatternColor());
            }

            @Override
            protected void inject(@Nullable TropicalFishEntity.Variant data, WriteView writeView, WrapperLookup lookup) {
                writeView.put("Variant", TropicalFishEntity.Variant.CODEC, data);
            }
        });
        PRESERVERS.add(new AbstractDataPreserver<WolfEntity, RegistryEntry<WolfSoundVariant>>(WolfEntity.class) {
            @Override
            protected @Nullable RegistryEntry<WolfSoundVariant> extract(WolfEntity wolfEntity, WriteView writeView, WrapperLookup lookup) {
                return wolfEntity.get(DataComponentTypes.WOLF_SOUND_VARIANT);
            }

            @Override
            protected void inject(@Nullable RegistryEntry<WolfSoundVariant> data, WriteView writeView, WrapperLookup lookup) {
                if(data != null) {
                    data.getKey().ifPresent((key) -> writeView.put("sound_variant", RegistryKey.createCodec(RegistryKeys.WOLF_SOUND_VARIANT), key));
                }
            }
        });
        PRESERVERS.add(new AbstractDataPreserver<PandaEntity, NbtWriteView>(PandaEntity.class) {
            private static final String[] KEYS = new String[] {"MainGene", "HiddenGene"};
            @Override
            protected @NonNull NbtWriteView extract(PandaEntity pandaEntity, WriteView writeView, WrapperLookup lookup) {
                NbtWriteView nbt = NbtWriteView.create(TODLogger.getInstance().getErrorReporter());
                NbtCompound tag = ((NbtWriteView) writeView).getNbt();
                copyDataFrom(tag, nbt);
                return nbt;
            }

            @Override
            protected void inject(@Nullable NbtWriteView data, WriteView writeView, WrapperLookup lookup) {
                if(data != null) {
                    copyDataFrom(data.getNbt(), writeView);
                }
            }

            private static void copyDataFrom(NbtCompound from, WriteView to) {
                for(String s : KEYS) {
                    from.get(s, Gene.CODEC).ifPresent((g) -> to.put(s, Gene.CODEC, g));
                }
            }
        });
        PRESERVERS.add(new AbstractDataPreserver<ZombieVillagerEntity, VillagerData>(ZombieVillagerEntity.class) {
            @Override
            protected @Nullable VillagerData extract(ZombieVillagerEntity zombieVillagerEntity, WriteView writeView, WrapperLookup lookup) {
                return zombieVillagerEntity.getVillagerData();
            }

            @Override
            protected void inject(@Nullable VillagerData data, WriteView writeView, WrapperLookup lookup) {
                if(data != null) {
                    writeView.put("VillagerData", VillagerData.CODEC, data);
                }
            }
        });

        SETTERS.add(new AbstractDataSetter<>(CommandBlockMinecartEntity.class) {
            @Override
            protected void setData(Entity original, CommandBlockMinecartEntity transmuted, WriteView view) {
                BlockState state = (switch(Lib.getRandomElementFrom(Type.values())) {
                    case SEQUENCE -> Blocks.CHAIN_COMMAND_BLOCK;
                    case AUTO -> Blocks.REPEATING_COMMAND_BLOCK;
                    case REDSTONE -> Blocks.COMMAND_BLOCK;
                }).getDefaultState();
                view.put("DisplayState", BlockState.CODEC, state);
            }
        });
        SETTERS.add(new AbstractDataSetter<>(SpawnerMinecartEntity.class) {
            @Override
            protected void setData(Entity original, SpawnerMinecartEntity transmuted, WriteView view) {
                NbtWriteView originalData = NbtWriteView.create(TODLogger.getInstance().getErrorReporter());
                original.writeData(originalData);
                originalData.remove("Pos");
                originalData.remove("UUID");
                originalData.put("id", Identifier.CODEC, original.getRegistryManager().getOrThrow(RegistryKeys.ENTITY_TYPE).getId(original.getType()));
                Range<Integer> range = new Range<>(0, 15);
                MobSpawnerEntry entry = new MobSpawnerEntry(originalData.getNbt(), Optional.of(new CustomSpawnRules(range, range)), Optional.empty());
                WeightedPool<MobSpawnerEntry> pool = new WeightedPool.Builder<MobSpawnerEntry>().add(entry).build();
                view.put("SpawnPotentials", MobSpawnerEntry.DATA_POOL_CODEC, pool);
                view.put("SpawnData", MobSpawnerEntry.CODEC, entry);
            }
        });
        SETTERS.add(new AbstractDataSetter<>(LivingEntity.class) {
            @Override
            protected void setData(Entity original, LivingEntity transmuted, WriteView view) {
                LivingEntity entity = original instanceof LivingEntity l ? l : transmuted;
                EntityEquipment equipment = new EntityEquipment();
                for(EquipmentSlot slot : PlayerUtils.ARMOR_SLOTS) {
                    copyEquipment(slot, entity, transmuted, equipment);
                }
                copyEquipment(EquipmentSlot.MAINHAND, entity, transmuted, equipment);
                copyEquipment(EquipmentSlot.OFFHAND, entity, transmuted, equipment);
                view.put("equipment", EntityEquipment.CODEC, equipment);
            }

            private static void copyEquipment(EquipmentSlot slot, LivingEntity original, LivingEntity transmuted, EntityEquipment to) {
                ItemStack originalStack = original.getEquippedStack(slot);
                to.put(slot, originalStack.isEmpty() ? transmuted.getEquippedStack(slot) : originalStack);
            }
        });
        SETTERS.add(new AbstractDataSetter<>(MooshroomEntity.class) {
            @Override
            protected void setData(Entity original, MooshroomEntity transmuted, WriteView view) {
                MooshroomEntity.Variant v = Lib.getRandomElementFrom(MooshroomEntity.Variant.values());
                view.put("Type", MooshroomEntity.Variant.CODEC, v);
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static void addDeprecatedVariantPreserversWithIndexCodecs() {
        PRESERVERS.add(new EnumVariantPreserver<>(ParrotEntity.class, DataComponentTypes.PARROT_VARIANT, "Variant", ParrotEntity.Variant.INDEX_CODEC, ParrotEntity.Variant.DEFAULT));
        PRESERVERS.add(new EnumVariantPreserver<>(RabbitEntity.class, DataComponentTypes.RABBIT_VARIANT, "RabbitType", RabbitEntity.Variant.INDEX_CODEC, RabbitEntity.Variant.DEFAULT));
        PRESERVERS.add(new EnumVariantPreserver<>(LlamaEntity.class, DataComponentTypes.LLAMA_VARIANT, "Variant", LlamaEntity.Variant.INDEX_CODEC, LlamaEntity.Variant.DEFAULT));
        PRESERVERS.add(new EnumVariantPreserver<>(AxolotlEntity.class, DataComponentTypes.AXOLOTL_VARIANT, "Variant", AxolotlEntity.Variant.INDEX_CODEC, AxolotlEntity.Variant.DEFAULT));
        PRESERVERS.add(new EnumVariantPreserver<>(SheepEntity.class, DataComponentTypes.SHEEP_COLOR, "Color", DyeColor.INDEX_CODEC, DyeColor.WHITE));
    }

    public MobTransmutationTruth() {
        super(DURATION);
    }

    @Override
    public String getName() {
        return "mobtransmutation";
    }

    @Override
    public String getDisplayName() {
        return "Mob Transmutation";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        LivingEntityHurtCallback.EVENT.register(this);
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return true;
    }

    @Override
    public Float apply(LivingEntity livingEntity, DamageSource damageSource, Float aFloat) {
        if(shouldIgnore(damageSource.getAttacker(), livingEntity, (le) -> aFloat >= le.getHealth())) {
            return aFloat;
        }
        tryTransmuteEntity(livingEntity, damageSource, aFloat);
        return aFloat;
    }

    public static void onVehicleHit(VehicleEntity target, DamageSource source, float amount) {
        if(shouldIgnore(source.getAttacker(), target, (v) -> v.getDamageWobbleStrength() + amount * 10 > 40)) {
            return;
        }
        tryTransmuteEntity(target, source, amount);
    }

    private static <T extends Entity> boolean shouldIgnore(Entity attacker, T target, Predicate<T> p) {
        return attacker == null || !VALID_MOBS.contains(target.getType()) || IGNORE_LIST.remove(target.getUuid()) || p.test(target);
    }

    private static void tryTransmuteEntity(Entity target, DamageSource source, float damage) {
        World world = target.getEntityWorld();
        if(source.getAttacker() instanceof PlayerEntity player && !world.isClient() && TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.MOB_TRANSMUTATION)) {
            EntityType<? extends Entity> type;
            //noinspection StatementWithEmptyBody
            while((type = Lib.getRandomElementFrom(VALID_MOBS)) == EntityType.PLAYER || type == target.getType());
            Entity spawn = type.create(PlayerUtils.getServerWorldFromPlayer(player), (entity) -> {
                NbtWriteView view = NbtWriteView.create(TODLogger.getInstance().getErrorReporter());
                NbtWriteView newView = NbtWriteView.create(TODLogger.getInstance().getErrorReporter());
                target.writeData(view);
                entity.writeData(newView);
                Collection<PreservedData> savedData = Lists.newArrayList();
                for(AbstractDataPreserver<? extends Entity, ?> preserver : PRESERVERS) {
                    if(preserver.canPreserveData(entity)) {
                        savedData.add(preserver.preserveDataFrom(entity, newView));
                    }
                }
                for(PreservedData data : savedData) {
                    data.inject(view);
                }
                for(AbstractDataSetter<? extends Entity> setter : SETTERS) {
                    if(setter.canSetData(entity)) {
                        setter.setDataFrom(target, entity, view);
                    }
                }
                if(target instanceof PlayerEntity) {
                    //remove UUID if transmuted player so entity doesn't steal player's UUID.
                    view.remove("UUID");
                }
                OptionalDouble speed = OptionalDouble.empty();
                Optional<EntityAttributeInstance> speedAttribute = Optional.empty();
                if(entity instanceof LivingEntity living) {
                    speed = (speedAttribute = Optional.ofNullable(living.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED))).stream().mapToDouble(EntityAttributeInstance::getBaseValue).findFirst();
                }
                entity.readData(NbtReadView.create(TODLogger.getInstance().getErrorReporter(), player.getRegistryManager(), view.getNbt()));
                if(speed.isPresent()) {
                    double base = speed.getAsDouble();
                    speedAttribute.ifPresent((instance) -> {
                        instance.setBaseValue(base);
                        instance.clearModifiers();
                    });
                }
            }, target.getBlockPos(), SpawnReason.MOB_SUMMONED, false, false);
            if(target instanceof PlayerEntity targetPlayer) {
                targetPlayer.damage(PlayerUtils.getServerWorldFromPlayer(targetPlayer), TODDamageSources.transmuted(targetPlayer.getRegistryManager()), Float.MAX_VALUE);
            }
            else {
                target.discard();
            }
            world.spawnEntity(spawn);
            if(spawn instanceof LivingEntity l) {
                IGNORE_LIST.add(l.getUuid());
                float damageToDo = Math.min(damage, l.getHealth() - 1);
                l.damage(PlayerUtils.getServerWorldFromPlayer(player), source, damageToDo);
                l.heal(damageToDo);
            }
            else if(spawn instanceof VehicleEntity v) {
                //basically do all the vehicle update on hit calls without calling the respective method or damaging the boat.
                ((EntityASMMixin) v).invokeScheduleVelocityUpdate();
                v.emitGameEvent(GameEvent.ENTITY_DAMAGE, source.getAttacker());
                if(v instanceof SpawnerMinecartEntity cart) {
                    cart.getLogic().getRenderedEntity(world, cart.getBlockPos());
                }
            }
        }
    }
}
