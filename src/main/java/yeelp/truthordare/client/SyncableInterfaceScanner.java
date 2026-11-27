package yeelp.truthordare.client;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import yeelp.truthordare.client.networking.StatusPayloadReceivers;
import yeelp.truthordare.model.IClientSideSyncable;
import yeelp.truthordare.util.AbstractClasspathScanner;

public final class SyncableInterfaceScanner extends AbstractClasspathScanner {

    public SyncableInterfaceScanner() {
        super("Client Side Syncables");
    }

    @Override
    protected ClassGraph setUpClassGraphSpecific(ClassGraph graph) {
        return graph;
    }

    @Override
    public void initialize() {
        this.info.forEach(StatusPayloadReceivers::addSyncable);
    }

    @Override
    protected ClassInfoList parseScanResult(ScanResult result) {
        return result.getClassesImplementing(IClientSideSyncable.class);
    }
}
