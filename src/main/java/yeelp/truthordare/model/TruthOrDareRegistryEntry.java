package yeelp.truthordare.model;

import net.minecraft.entity.player.PlayerEntity;
import yeelp.truthordare.event.PlayerTickCallback;

import java.util.function.Supplier;

public final class TruthOrDareRegistryEntry {
    private final Supplier<? extends ITruthOrDare> generator;
    private final ITruthOrDare instance;

    public TruthOrDareRegistryEntry(Supplier<? extends ITruthOrDare> generator) {
        this.generator = generator;
        this.instance = generator.get();
    }

    public String getName() {
        return this.instance.getName();
    }

    public ITruthOrDare createTruthOrDare() {
        return this.generator.get();
    }

    public Class<? extends ITruthOrDare> getEntryClass() {
        return this.instance.getClass();
    }

    public boolean is(ITruthOrDare truthOrDare) {
        return this.instance.getName().equals(truthOrDare.getName());
    }

    public boolean applicable(PlayerEntity player) {
        return this.instance.applicable(player);
    }

    public void registerCallbacks() {
        this.instance.registerCallbacks();
        if(instance instanceof IClientSideSyncable syncable) {
            PlayerTickCallback.EVENT.register(syncable);
        }
    }

    public boolean isTruth() {
        return this.instance.isTruth();
    }

    public boolean isDare() {
        return this.instance.isDare();
    }
}
