package yeelp.truthordare.util;

import com.google.common.collect.Iterators;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

public abstract class PlayerUtils {

    private PlayerUtils() {
        throw new RuntimeException("PlayerUtils not to be instantiated!");
    }

    public static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

    public static Optional<ServerPlayerEntity> getServerPlayer(PlayerEntity player) {
        return Optional.ofNullable(player).filter(ServerPlayerEntity.class::isInstance).map(ServerPlayerEntity.class::cast);
    }

    public static ServerWorld getServerWorldFromPlayer(PlayerEntity player) {
        return Objects.requireNonNull(player.getEntityWorld().getServer()).getWorld(player.getEntityWorld().getRegistryKey());
    }

    public static boolean isPlayerWorldClient(PlayerEntity player) {
        return player.getEntityWorld().isClient();
    }

    public static boolean isPlayerInDimension(PlayerEntity player, RegistryKey<World> dimension) {
        return player.getEntityWorld().getRegistryKey() == dimension;
    }

    public static Iterator<ItemStack> getArmorIterator(PlayerEntity player) {
        return new ArmorIterator(player);
    }

    public static int getItemCount(PlayerEntity player, Predicate<ItemStack> p) {
        AtomicInteger i = new AtomicInteger();
        Iterators.filter(player.getInventory().iterator(), p::test).forEachRemaining((s) -> i.addAndGet(s.getCount()));
        return i.get();
    }

    private static final class ArmorIterator implements Iterator<ItemStack> {
        private final PlayerEntity player;
        private int i = 0;

        ArmorIterator(PlayerEntity player) {
            this.player = player;
        }

        @Override
        public ItemStack next() {
            return this.player.getEquippedStack(ARMOR_SLOTS[this.i++]);
        }

        @Override
        public boolean hasNext() {
            return this.i < ARMOR_SLOTS.length;
        }
    }
}
