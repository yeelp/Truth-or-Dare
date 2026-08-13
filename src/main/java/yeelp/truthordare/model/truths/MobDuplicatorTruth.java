package yeelp.truthordare.model.truths;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.storage.NbtReadView;
import net.minecraft.storage.NbtWriteView;
import net.minecraft.world.World;
import yeelp.truthordare.TODLogger;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.LivingEntityHurtCallback;
import yeelp.truthordare.model.TruthsAndDares;
import yeelp.truthordare.util.Lib;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.UUID;

public final class MobDuplicatorTruth extends AbstractTruth implements LivingEntityHurtCallback {
    private static final int DURATION = Lib.convertMinutesAndSecondsToTicks(2, 30);
    private static final String DESC = "For %s, any non-player mob you hit duplicates (before taking damage)!".formatted(Lib.convertTicksToTime(DURATION));

    public MobDuplicatorTruth() {
        super(DURATION);
    }

    @Override
    public Float apply(LivingEntity target, DamageSource source, Float amount) {
        if(source.getAttacker() != null) {
            if(source.getAttacker() instanceof PlayerEntity player && !player.getEntityWorld().isClient() && TODAPI.accessor.isTruthOrDareActive(player, TruthsAndDares.MOB_DUPLICATOR)) {
                try {
                    Constructor<? extends LivingEntity> constructor = target.getClass().getConstructor(EntityType.class, World.class);
                    if(constructor.canAccess(null)) {
                        LivingEntity duped = constructor.newInstance(target.getType(), target.getEntityWorld());
                        UUID uuid = duped.getUuid();
                        NbtWriteView view = NbtWriteView.create(TODLogger.getInstance().getErrorReporter());
                        target.writeData(view);
                        view.remove("Passengers");
                        duped.readData(NbtReadView.create(TODLogger.getInstance().getErrorReporter(), target.getRegistryManager(), view.getNbt()));
                        duped.setUuid(uuid);
                        target.getEntityWorld().spawnEntity(duped);
                    }
                    else {
                        TODLogger.getInstance().warn("Unable to access constructor for entity: " + target.getClass().getSimpleName() + ", ignoring...");
                    }
                } catch(NoSuchMethodException e) {
                    TODLogger.getInstance().err("Could not find entity constructor for entity: " + target.getClass().getSimpleName());
                    TODLogger.getInstance().dumpStackTrace(e.getStackTrace());
                    throw new RuntimeException(e);
                } catch(InvocationTargetException | InstantiationException | IllegalAccessException e) {
                    TODLogger.getInstance().err("Unable to construct new entity: " + target.getClass().getSimpleName());
                    TODLogger.getInstance().dumpStackTrace(e.getStackTrace());
                    throw new RuntimeException(e);
                }
            }
        }
        return amount;
    }

    @Override
    protected void tickAdditionalEffectLogic(PlayerEntity player) {
        //nothing
    }

    @Override
    public String getName() {
        return "mobduplicator";
    }

    @Override
    public String getDisplayName() {
        return "Mob Duplicator";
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
    public void apply(PlayerEntity player) {
        //nothing
    }

    @Override
    public void end(PlayerEntity player) {
        //nothing
    }
}
