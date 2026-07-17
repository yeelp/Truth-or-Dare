package yeelp.truthordare;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import net.fabricmc.loader.api.FabricLoader;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static ModConfig instance;
    private static final String PATH = ModConsts.MODID + ".json";
    private static final Gson GSON = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.IDENTITY).setPrettyPrinting().excludeFieldsWithModifiers(Modifier.PRIVATE).create();

    public final boolean debug = false;
    public final GameOptions game = new GameOptions();

    public record CommentedConfigOption<T>(T option, String comment) {
        //empty
    }

    private static final class CommentedConfigOptionTypeAdapter<T> extends TypeAdapter<CommentedConfigOption<T>> {
        static final String COMMENT = "//COMMENT: ";
        private final String originalComment;
        private final TypeAdapter<T> wrappedAdapter;

        CommentedConfigOptionTypeAdapter(CommentedConfigOption<T> ref, TypeAdapter<T> wrappedAdapter) {
            this.originalComment = ref.comment();
            this.wrappedAdapter = wrappedAdapter;
        }

        @Override
        public void write(JsonWriter jsonWriter, CommentedConfigOption<T> commentedConfigOption) throws IOException {
            jsonWriter.value(COMMENT + commentedConfigOption.comment());
            wrappedAdapter.write(jsonWriter, commentedConfigOption.option());
        }

        @Override
        public CommentedConfigOption<T> read(JsonReader jsonReader) throws IOException {
            JsonToken token = jsonReader.peek();
            if(token == JsonToken.NULL) {
                jsonReader.nextNull();
                return null;
            }
            return new CommentedConfigOption<>(this.wrappedAdapter.read(jsonReader), this.originalComment);
        }
    }

    public static final class GameOptions {
        public final CommentedConfigOption<Integer> initialGracePeriod = new CommentedConfigOption<>(3600, "The initial grace period a player receives before getting their first truth or dare prompt. Set to zero to receive a prompt immediately upon joining the world");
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
        }
        else {
            instance = new ModConfig();
        }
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
            String raw = GSON.toJson(instance);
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
