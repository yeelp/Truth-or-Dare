package yeelp.truthordare.model.dares;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityAllowDropsCallback;
import yeelp.truthordare.event.LivingEntityDeathCallback;
import yeelp.truthordare.event.LivingEntityHurtCallback;
import yeelp.truthordare.util.Lib;
import yeelp.truthordare.util.PlayerUtils;
import yeelp.truthordare.util.TODDamageSources;

import java.util.Optional;
import java.util.UUID;

public final class PiguDare extends AbstractFailableDare implements LivingEntityHurtCallback, LivingEntityAllowDropsCallback, LivingEntityDeathCallback {
    private static final int DURATION = Lib.convertMinutesToTicks(5);
    private static final String DESC = "Guard Pigu and don't abandon them for %s.".formatted(Lib.convertTicksToTime(DURATION)),
        IS_PIGU = "isPigu",
        PIGU_UUID_LEAST = "PiguUUIDLeast",
        PIGU_UUID_MOST = "PiguUUIDMost";
    private static final Text NAME = Text.empty().append("Pigu").formatted(Formatting.DARK_AQUA);
    private PigEntity pigu;
    private UUID piguUuid;
    private DamageSource src;

    public PiguDare() {
        super(DURATION);
    }

    @Override
    public Optional<String> getProgressBarText() {
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "pigu";
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public void registerCallbacks() {
        LivingEntityHurtCallback.EVENT.register(this);
        LivingEntityAllowDropsCallback.EVENT.register(this);
    }

    @Override
    public void apply(PlayerEntity player) {
        this.createPigu(player);
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        if(this.piguUuid != null) {
            Entity e = player.getEntityWorld().getEntityAnyDimension(this.piguUuid);
            if(!(e instanceof PigEntity)) {
                this.createPigu(player);
            }
            else {
                this.pigu = (PigEntity) e;
            }
            this.piguUuid = null;
        }
        if(this.pigu.isDead()) {
            player.sendMessage(this.src == null ? this.pigu.getDamageTracker().getDeathMessage() : this.src.getDeathMessage(this.pigu), false);
            this.markFailed();
            return;
        }
        boolean lost = this.pigu.getLeashHolder() != player;
        BlockPos pos = player.getBlockPos();
        if(!pos.equals(this.pigu.getBlockPos()) && hasValidPos(this.pigu) && hasValidPos(player)) {
            lost |= Optional.ofNullable(this.pigu.getNavigation().findPathTo(player, 0)).filter(Path::reachesTarget).isEmpty();
        }
        if(lost) {
            DamageSource src = TODDamageSources.loneliness(player.getRegistryManager());
            this.pigu.damage(PlayerUtils.getServerWorldFromPlayer(player), src, Float.MAX_VALUE);
            player.sendMessage(src.getDeathMessage(this.pigu), false);
            this.markFailed();
            return;
        }
        player.getEntityWorld().getEntitiesByClass(HostileEntity.class, Box.from(BlockBox.create(pos.north(16).east(16).up(16), pos.down(16).south(16).west(16))), (entity) -> entity.getAttacker() != player && entity.canSee(this.pigu)).forEach((entity) -> entity.setAttacker(this.pigu));
    }

    @Override
    public boolean applicable(PlayerEntity player) {
        return !PlayerUtils.isPlayerInDimension(player, World.END);
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        super.readFromNbt(nbt);
        this.piguUuid = new UUID(nbt.getLong(PIGU_UUID_MOST, 0L), nbt.getLong(PIGU_UUID_LEAST, 0L));
    }

    @Override
    public NbtCompound writeToNbt() {
        NbtCompound nbt = super.writeToNbt();
        if(this.pigu != null) {
            UUID uuid = this.pigu.getUuid();
            nbt.putLong(PIGU_UUID_LEAST, uuid.getLeastSignificantBits());
            nbt.putLong(PIGU_UUID_MOST, uuid.getMostSignificantBits());
        }
        return nbt;
    }

    @Override
    public void end(PlayerEntity player) {
        super.end(player);
        this.pigu.discard();
    }

    @Override
    public Float apply(LivingEntity livingEntity, DamageSource damageSource, Float aFloat) {
        getPiguDareFromPig(livingEntity).ifPresent((piguDare) -> piguDare.src = damageSource);
        return aFloat;
    }

    @Override
    public void onDeath(ServerWorld world, LivingEntity target, DamageSource src) {
        getPiguDareFromPig(target).ifPresent((dare) -> dare.pigu.detachLeashWithoutDrop());
    }

    @Override
    public boolean test(LivingEntity livingEntity, DamageSource damageSource) {
        return getPiguDareFromPig(livingEntity).isPresent();
    }

    private static Optional<PiguDare> getPiguDareFromPig(LivingEntity entity) {
        if(entity instanceof PigEntity pig && pig.getLeashHolder() instanceof PlayerEntity player) {
            return TODAPI.accessor.getTruthOrDare(player, PiguDare.class).filter((dare) -> dare.pigu == pig);
        }
        return Optional.empty();
    }

    private void createPigu(@NotNull PlayerEntity player) {
        this.pigu = new PigEntity(EntityType.PIG, player.getEntityWorld());
        this.pigu.refreshPositionAndAngles(player.getBlockPos().up(), 0.0f, 0.0f);
        this.pigu.attachLeash(player, true);
        this.pigu.setCustomName(NAME);
        NbtCompound data = new NbtCompound();
        data.putBoolean(IS_PIGU, true);
        NbtComponent nbt = NbtComponent.of(data);
        this.pigu.setComponent(DataComponentTypes.CUSTOM_DATA, nbt);
        player.getEntityWorld().spawnEntity(this.pigu);
    }

    private static boolean hasValidPos(Entity e) {
        return e.isOnGround() || e.isInFluid();
    }
}
