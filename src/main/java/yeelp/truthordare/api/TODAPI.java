package yeelp.truthordare.api;

import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.api.impl.TODAPIImpl;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;

@NeedsInitialization(name = TODInitialization.API)
public abstract class TODAPI {
    public static TODAPIAccessor accessor;
    public static TODAPIMutator mutator;

    @SuppressWarnings("ResultOfMethodCallIgnored")
    @Initializer
    public static void init() {
        TODAPIImpl.values();
    }
}
