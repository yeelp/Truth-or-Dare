package yeelp.truthordare.client;

import yeelp.truthordare.AbstractTODModInitializer;
import yeelp.truthordare.meta.NeedsInitialization.InitializationSide;
import yeelp.truthordare.util.AbstractClasspathScanner;

public final class TruthOrDareClient extends AbstractTODModInitializer {

    public TruthOrDareClient() {
        super(InitializationSide.CLIENT);
    }

    @Override
    protected void beforeClassInitialization() {
        super.beforeClassInitialization();
        AbstractClasspathScanner syncablesScanner = new SyncableInterfaceScanner();
        syncablesScanner.scanProject();
        syncablesScanner.initialize();
    }
}
