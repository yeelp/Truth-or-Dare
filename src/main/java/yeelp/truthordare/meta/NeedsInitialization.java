package yeelp.truthordare.meta;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface NeedsInitialization {

    /**
     * Get the name of this object that needs initialization
     * @return The name.
     */
    String name();

    /**
     * Get a list of objects that must be initialized before this one.
     * @return An array of all objects that need to be initialized first.
     */
    String[] dependencies() default {};


    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Initializer {

    }
}
