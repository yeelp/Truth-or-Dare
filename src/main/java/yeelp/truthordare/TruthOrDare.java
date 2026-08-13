package yeelp.truthordare;

import net.minecraft.util.Identifier;
import yeelp.truthordare.meta.NeedsInitialization.InitializationSide;

public final class TruthOrDare extends AbstractTODModInitializer {

    public TruthOrDare() {
        super(InitializationSide.SERVER);
    }

    public static Identifier createIdentifier(String id) {
        return Identifier.of(ModConsts.MODID, id);
    }

    @Override
    protected void beforeClassInitialization() {
        ModConfig.init();
    }
}
