package yeelp.truthordare;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public final class TruthOrDare implements ModInitializer {

    @Override
    public void onInitialize() {
        TODLogger.createLogger();
        ModConfig.init();
        AnnotationScanner.getInstance().scanProject();

        AnnotationScanner.getInstance().initialize();
    }

    public static Identifier createIdentifier(String id) {
        return Identifier.of(ModConsts.MODID, id);
    }
}
