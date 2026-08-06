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
     *
     * @return The name.
     */
    String name();

    /**
     * Get a list of objects that must be initialized before this one. Defaults to empty, which is no objects have to be initialized before this one.
     *
     * @return An array of all objects that need to be initialized first.
     */
    String[] dependencies() default {};

    /**
     * Get the sides this object needs to be initialized on. The object will only be initialized on the sides it is specified on. Defaults to both client and server.
     *
     * @return An array of the sides this object should have its initializer method called on.
     */
    InitializationSide[] sides() default {InitializationSide.SERVER};


    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Initializer {

    }

    enum InitializationSide {
        CLIENT,
        SERVER
    }
}
