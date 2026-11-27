package yeelp.truthordare;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import yeelp.truthordare.meta.NeedsInitialization.InitializationSide;
import yeelp.truthordare.util.AbstractClasspathScanner;

public abstract class AbstractTODModInitializer implements ModInitializer, ClientModInitializer{
    private final InitializationSide side;

    protected AbstractTODModInitializer(InitializationSide side) {
        this.side = side;
        TODLogger.createLogger();
    }

    private void init() {
        AbstractClasspathScanner scanner = new AnnotationScanner(this.side);
        scanner.scanProject();
        this.beforeClassInitialization();
        scanner.initialize();
        this.afterClassInitialization();
    }

    @Override
    public final void onInitialize() {
        this.init();
    }

    @Override
    public final void onInitializeClient() {
        this.init();
    }

    protected void beforeClassInitialization() {

    }

    protected void afterClassInitialization() {

    }
}
