package yeelp.truthordare;

import com.google.common.base.Functions;
import net.minecraft.util.ErrorReporter;
import net.minecraft.util.ErrorReporter.Logging;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.function.BiConsumer;

public final class TODLogger {
    private static TODLogger instance;
    private static boolean created = false;
    private Logger logger;
    private ErrorReporter errorReporter;
    private static final String LOG_PREFIX = createPrefix();
    private static final String DEBUG_LOG_PREFIX = createPrefix("(DEBUG)");
    private static final String FATAL_LOG_PREFIX = createPrefix("(FATAL)");

    public static TODLogger getInstance() {
        if(!created) {
            throw new IllegalStateException("Logger can't be retrieved before it is created!");
        }
        return instance == null ? instance = new TODLogger() : instance;
    }

    public static void createLogger() {
        if(created) {
            return;
        }
        created = true;
        getInstance().logger = LoggerFactory.getLogger(ModConsts.MODID);
        getInstance().errorReporter = new Logging(getInstance().logger);
    }

    private void log(String prefix, String msg, BiConsumer<Logger, String> logAction) {
        logAction.accept(this.logger, String.format("%s %s", prefix, msg));
    }

    private void log(String msg, BiConsumer<Logger, String> logAction) {
        this.log(LOG_PREFIX, msg, logAction);
    }

    public void debug(String msg) {
        if(!ModConfig.getInstance().debug) {
            return;
        }
        this.log(DEBUG_LOG_PREFIX, msg, Logger::info);
    }

    public void info(String msg) {
        this.log(msg, Logger::info);
    }

    public void warn(String msg) {
        this.log(msg, Logger::warn);
    }

    public void err(String msg) {
        this.log(msg, Logger::error);
    }

    public void fatal(String msg) {
        this.log(FATAL_LOG_PREFIX, msg, Logger::error);
    }

    public void dumpStackTrace(StackTraceElement[] trace) {
        Arrays.stream(trace).map(Functions.toStringFunction()).forEach(this::fatal);
    }

    private static String createPrefix(String prefix) {
        return String.format("[%s %s", ModConsts.MOD_NAME.toUpperCase(), prefix).trim().concat("]");
    }

    private static String createPrefix() {
        return createPrefix("");
    }

    public ErrorReporter getErrorReporter() {
        return this.errorReporter;
    }
}
