package yeelp.truthordare.util;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import yeelp.truthordare.ModConsts;
import yeelp.truthordare.TODLogger;

import java.util.List;

public abstract class AbstractClasspathScanner {
    protected List<Class<?>> info;
    private final String name;

    protected AbstractClasspathScanner(String name) {
        this.name = name;
    }

    public final void scanProject() {
        try(ScanResult result = this.createClassGraph().scan()) {
            this.info = this.parseScanResult(result).loadClasses();
            TODLogger.getInstance().debug(String.format("%s found %s classes to process", this.name, this.info.size()));
        }
    }

    private ClassGraph createClassGraph() {
        ClassGraph graph = new ClassGraph().overrideClassLoaders(this.getClass().getClassLoader()).enableClassInfo().acceptPackages("yeelp."+ModConsts.MODID);
        return this.setUpClassGraphSpecific(graph);
    }

    protected abstract ClassGraph setUpClassGraphSpecific(ClassGraph graph);

    public abstract void initialize();

    protected abstract ClassInfoList parseScanResult(ScanResult result);
}
