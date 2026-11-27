package yeelp.truthordare.util;

import com.google.common.collect.Sets;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCollisionHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.*;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.client.networking.StatusPayloadReceivers;
import yeelp.truthordare.mixin.FluidBlockASMMixin;
import yeelp.truthordare.mixin.RootFluidASMMixin;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.model.truths.FluidFakeOutTruth;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public enum FluidBehaviourSwapper {
    LAVA {
        @Override
        Fluid getStillFluid() {
            return Fluids.LAVA;
        }

        @Override
        Fluid getFlowingFluid() {
            return Fluids.FLOWING_LAVA;
        }

        @Override
        public TagKey<Fluid> getTag() {
            return FluidTags.LAVA;
        }

        @Override
        FluidBlock getFluidBlock() {
            return (FluidBlock) Blocks.LAVA;
        }

        @Override
        public CameraSubmersionType getCameraSubmersionType() {
            return CameraSubmersionType.LAVA;
        }
    },
    WATER {
        @Override
        Fluid getStillFluid() {
            return Fluids.WATER;
        }

        @Override
        Fluid getFlowingFluid() {
            return Fluids.FLOWING_WATER;
        }

        @Override
        public TagKey<Fluid> getTag() {
            return FluidTags.WATER;
        }

        @Override
        FluidBlock getFluidBlock() {
            return (FluidBlock) Blocks.WATER;
        }

        @Override
        public CameraSubmersionType getCameraSubmersionType() {
            return CameraSubmersionType.WATER;
        }
    };

    private final Set<UUID> swappingBehavioursForEntity = Sets.newHashSet();
    private static @Nullable FluidBehaviourSwapper cancelCallsFrom = null;

    public void swapCollisionBehaviour(Fluid currentFluid, World world, BlockPos pos, Entity entity, EntityCollisionHandler handler) {
        if(this.swappingBehavioursForEntity.contains(entity.getUuid())) {
            return;
        }
        Fluid mimic = currentFluid.isStill(world.getFluidState(pos)) ? this.getStillFluid() : this.getFlowingFluid();
        this.swappingBehavioursForEntity.add(entity.getUuid());
        ((RootFluidASMMixin) mimic).invokeOnEntityCollision(world, pos, entity, handler);
        this.swappingBehavioursForEntity.remove(entity.getUuid());
    }

    public FluidState swapFluidState(FluidState original) {
        return ((FluidBlockASMMixin) this.getFluidBlock()).invokeGetFluidState(original.getBlockState());
    }

    public void setCancelCallingFrom() {
        if(cancelCallsFrom == null) {
            cancelCallsFrom = this;
        }
    }

    public static void cleanUp() {
        cancelCallsFrom = null;
    }

    public boolean shouldCancelCall() {
        return cancelCallsFrom == this;
    }

    abstract Fluid getStillFluid();

    abstract Fluid getFlowingFluid();

    abstract FluidBlock getFluidBlock();

    public abstract CameraSubmersionType getCameraSubmersionType();

    public abstract TagKey<Fluid> getTag();

    public FluidBehaviourSwapper opposite() {
        return this == FluidBehaviourSwapper.WATER ? FluidBehaviourSwapper.LAVA : FluidBehaviourSwapper.WATER;
    }

    public static boolean isBehaviourSwappable(Entity entity) {
        return entity instanceof PlayerEntity player && isActive(player);
    }

    private static boolean isActive(PlayerEntity player) {
        if(player.getEntityWorld().isClient()) {
            return StatusPayloadReceivers.isTrackedClient(FluidFakeOutTruth.class, player);
        }
        return TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.FLUID_FAKE_OUT);
    }

    public static Optional<FluidBehaviourSwapper> getOriginalFluidEnum(Fluid fluid) {
        return Optional.ofNullable(fluid instanceof WaterFluid ? FluidBehaviourSwapper.WATER : (fluid instanceof LavaFluid ? FluidBehaviourSwapper.LAVA : null));
    }

    public static FluidBehaviourSwapper getOriginalFluidEnum(TagKey<Fluid> tag) {
        return tag == FluidTags.WATER ? FluidBehaviourSwapper.WATER : FluidBehaviourSwapper.LAVA;
    }
}
