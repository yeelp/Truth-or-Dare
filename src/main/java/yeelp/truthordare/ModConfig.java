package yeelp.truthordare;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import yeelp.truthordare.model.DifficultyMode;
import yeelp.truthordare.model.GameMode;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class ModConfig {
    private static ModConfig instance;
    private static final String PATH = ModConsts.MODID + ".json";
    private static final Gson GSON = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.IDENTITY).setPrettyPrinting().excludeFieldsWithModifiers(Modifier.STATIC).create();

    public boolean debug = false;
    public final GameOptions game = new GameOptions();

    public record CommentedConfigOption<T>(T option, String comment) {
        static <T> T get(CommentedConfigOption<T> option) {
            return option.option();
        }

        static <T> Optional<CommentedConfigOption<T>> preserveCommentFrom(CommentedConfigOption<T> target, CommentedConfigOption<T> from) {
            if(target.comment().equals(from.comment())) {
                return Optional.empty();
            }
            return Optional.of(new CommentedConfigOption<>(target.option(), from.comment()));
        }
    }

    public static final class GameOptions {
        private CommentedConfigOption<Integer> initialGracePeriod = new CommentedConfigOption<>(3600, "The initial grace period a player receives before getting their first truth or dare prompt. Set to zero to receive a prompt immediately upon joining the world");
        private CommentedConfigOption<Boolean> affectCreativePlayers = new CommentedConfigOption<>(false, "If true, creative mode players will still receive truth or dare prompts");
        private CommentedConfigOption<GameMode> gameMode = new CommentedConfigOption<>(GameMode.REGULAR, "The game mode which can be REGULAR: one truth and dare are given each prompt. DOUBLE_TRUTH: only truths are given each prompt. DOUBLE_DARE: only dares are given each prompt.");
        private CommentedConfigOption<DifficultyMode> difficultyMode = new CommentedConfigOption<>(DifficultyMode.NORMAL, "The difficulty which can be EASY: Truth and Dare descriptions are shown, failing a dare applies strong Wither and Hunger effects. NORMAL: Truth and Dare descriptions are hidden, failing a dare kills the player. HARD: Same as NORMAL, but the player also has their inventory cleared on a failed dare. VERY_HARD: Same as HARD, but the player also has their respawn point reset on a failed dare.");
        private CommentedConfigOption<Integer> gracePeriodOnCompletedDare = new CommentedConfigOption<>(600, "The grace period given to a player when they complete a dare. Set to 0 for no grace period.");

        public int getInitialGracePeriod() {
            return CommentedConfigOption.get(this.initialGracePeriod);
        }

        public boolean doesAffectCreativePlayers() {
            return CommentedConfigOption.get(this.affectCreativePlayers);
        }

        public GameMode getTODGameMode() {
            return CommentedConfigOption.get(this.gameMode);
        }

        public DifficultyMode getTODDifficultyMode() {
            return CommentedConfigOption.get(this.difficultyMode);
        }

        public int getGracePeriodOnCompletedDare() {
            return CommentedConfigOption.get(this.gracePeriodOnCompletedDare);
        }

        void preserveCommentsFrom(GameOptions from) {
            CommentedConfigOption.preserveCommentFrom(this.initialGracePeriod, from.initialGracePeriod).ifPresent((option) -> this.initialGracePeriod = option);
            CommentedConfigOption.preserveCommentFrom(this.affectCreativePlayers, from.affectCreativePlayers).ifPresent((option) -> this.affectCreativePlayers = option);
            CommentedConfigOption.preserveCommentFrom(this.gameMode, from.gameMode).ifPresent((option) -> this.gameMode = option);
            CommentedConfigOption.preserveCommentFrom(this.difficultyMode, from.difficultyMode).ifPresent((option) -> this.difficultyMode = option);
            CommentedConfigOption.preserveCommentFrom(this.gracePeriodOnCompletedDare, from.gracePeriodOnCompletedDare).ifPresent((option) -> this.gracePeriodOnCompletedDare = option);
        }
    }

    public static void init() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(PATH);
        if(Files.exists(path)) {
            try(FileReader reader = new FileReader(path.toFile())) {
                instance = GSON.fromJson(reader, ModConfig.class);
            }
            catch(IOException e) {
                TODLogger.getInstance().fatal("Could not read from config!");
                TODLogger.getInstance().dumpStackTrace(e.getStackTrace());
                throw new RuntimeException(e);
            }
            if(instance == null) {
                instance = new ModConfig();
            }
        }
        else {
            instance = new ModConfig();
        }
        instance.game.preserveCommentsFrom(new ModConfig().game);
        Path parent = path.getParent();
        try(FileWriter writer = new FileWriter(path.toFile())) {
            if(!Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            else if(!Files.isDirectory(parent)) {
                String msg = String.format("Parent path %s is not a directory!", parent);
                TODLogger.getInstance().fatal(msg);
                throw new RuntimeException(msg);
            }
            TODLogger.getInstance().info("DEBUG: "+instance.debug);
            TODLogger.getInstance().info("Initial: "+instance.game.initialGracePeriod);
            String raw = GSON.toJson(instance);
            TODLogger.getInstance().debug(raw);
            writer.write(raw);
        }
        catch(IOException e) {
            TODLogger.getInstance().fatal("Could not write to config!");
            TODLogger.getInstance().dumpStackTrace(e.getStackTrace());
            throw new RuntimeException(e);
        }
    }

    public static ModConfig getInstance() {
        return instance == null ? instance = new ModConfig() : instance;
    }
}
