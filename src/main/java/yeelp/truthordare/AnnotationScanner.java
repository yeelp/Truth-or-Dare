package yeelp.truthordare;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.InitializationSide;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.util.AbstractClasspathScanner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public final class AnnotationScanner extends AbstractClasspathScanner {
    private final InitializationSide side;

    AnnotationScanner(InitializationSide side) {
        super("TOD Initialization Scanner "+side.toString());
        this.side = side;
    }

    @Override
    protected ClassGraph setUpClassGraphSpecific(ClassGraph graph) {
        return graph.enableAnnotationInfo();
    }

    @Override
    protected ClassInfoList parseScanResult(ScanResult result) {
        return result.getClassesWithAnnotation(NeedsInitialization.class).filter((info) -> info.getAnnotationInfo(NeedsInitialization.class).toStringWithSimpleNames().contains(InitializationSide.class.getSimpleName().concat(".").concat(this.side.toString())));
    }

    @Override
    public void initialize() {
        List<String> loaded = Lists.newArrayList();
        Map<Class<?>, Integer> visited = Maps.newHashMap();
        boolean loadedSomething = false;
        while(!this.info.isEmpty()) {
            Class<?> clazz = this.info.removeFirst();
            NeedsInitialization meta = clazz.getAnnotation(NeedsInitialization.class);
            if(Arrays.stream(meta.dependencies()).allMatch(loaded::contains)) {
                Method initializer = Arrays.stream(clazz.getMethods()).filter((m) -> m.getAnnotation(Initializer.class) != null).findFirst().filter((m) -> Modifier.isStatic(m.getModifiers())).orElseThrow(() -> new NoSuchElementException(String.format("Class %s marked with NeedsInitialization, but no method annotated with Initializer exists, or the method is not static!", clazz.getSimpleName())));
                try {
                    TODLogger.getInstance().debug("Initializing class: "+clazz.getSimpleName());
                    initializer.invoke(null);
                } catch(IllegalAccessException | InvocationTargetException e) {
                    TODLogger.getInstance().dumpStackTrace(e.getStackTrace());
                    throw new RuntimeException(e);
                }
                loaded.add(meta.name());
                loadedSomething = true;
            }
            else {
                //not elegant, but likely not a big deal;
                //add the class back to the list so that we can go load the dependencies.
                this.info.add(clazz);
                if(!loadedSomething && visited.merge(clazz, meta.dependencies().length, (i, j) -> --i) <= 0) {
                    //Likely has a circular dependency
                    TODLogger.getInstance().fatal("Can not load "+clazz.getSimpleName()+" after "+meta.dependencies().length+" tries!");
                    throw new RuntimeException("Can not load everything in time!");
                }
                loadedSomething = false;
            }
        }
        TODLogger.getInstance().info(String.format("Truth or Dare %s initialization complete!", this.side));
    }
}
