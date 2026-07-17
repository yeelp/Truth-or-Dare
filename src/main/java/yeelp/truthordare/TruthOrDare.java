package yeelp.truthordare;

import net.fabricmc.api.ModInitializer;

public final class TruthOrDare implements ModInitializer {

    @Override
    public void onInitialize() {
        TODLogger.createLogger();
        ModConfig.init();
        AnnotationScanner.getInstance().scanProject();

        AnnotationScanner.getInstance().initialize();
    }
}
