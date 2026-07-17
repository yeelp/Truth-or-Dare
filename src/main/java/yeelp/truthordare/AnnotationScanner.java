package yeelp.truthordare;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public final class AnnotationScanner {
    private static AnnotationScanner instance;
    private List<Class<?>> info;

    public void scanProject() {
        try(ScanResult result = new ClassGraph().overrideClassLoaders(this.getClass().getClassLoader()).enableClassInfo().enableAnnotationInfo().acceptPackages("yeelp."+ModConsts.MODID).scan()) {
            this.info = result.getClassesWithAnnotation(NeedsInitialization.class).loadClasses();
            TODLogger.getInstance().debug(String.format("Found %d classes needing initialization", this.info.size()));
        }
    }

    public void initialize() {
        List<String> loaded = Lists.newArrayList();
        Map<Class<?>, Integer> visited = Maps.newHashMap();
        boolean loadedSomething = false;
        while(!this.info.isEmpty()) {
            Class<?> clazz = this.info.removeFirst();
            TODLogger.getInstance().debug(clazz.getSimpleName());
            TODLogger.getInstance().debug(""+clazz.getAnnotations().length);
            TODLogger.getInstance().debug(NeedsInitialization.class.getClassLoader().toString());
            TODLogger.getInstance().debug(clazz.getAnnotations()[0].annotationType().getClassLoader().toString());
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
                    TODLogger.getInstance().fatal("Can not load "+clazz.getSimpleName()+"after "+meta.dependencies().length+" tries!");
                    throw new RuntimeException("Can not load everything in time!");
                }
                loadedSomething = false;
            }
        }
        TODLogger.getInstance().info("Truth or Dare initialization complete!");
    }

    public static AnnotationScanner getInstance() {
        return instance == null ? instance = new AnnotationScanner() : instance;
    }
}
