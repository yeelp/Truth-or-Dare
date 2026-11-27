package yeelp.truthordare.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import yeelp.truthordare.TruthOrDare;

public final class DamageSourceReference {
    private final RegistryKey<DamageType> key;
    private RegistryEntry<DamageType> type;
    private DamageSource baseSrc;
    public DamageSourceReference(String id) {
        this.key = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, TruthOrDare.createIdentifier(id));
    }

    public DamageSource getDamageSource(DynamicRegistryManager manager) {
        return baseSrc != null ? baseSrc : (baseSrc = new DamageSource(this.getType(manager)));
    }

    public DamageSource getDamageSource(DynamicRegistryManager manager, Entity attacker) {
        return new DamageSource(this.getType(manager), attacker);
    }

    private RegistryEntry<DamageType> getType(DynamicRegistryManager manager) {
        return this.type != null ? this.type : (this.type = manager.getOrThrow(RegistryKeys.DAMAGE_TYPE).getOrThrow(this.key));
    }
}
