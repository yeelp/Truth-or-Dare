package yeelp.truthordare.model;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Pair;

import java.util.function.Function;

public enum GameMode {
    REGULAR(GameMode::pickTruth, GameMode::pickDare),
    DOUBLE_TRUTH(GameMode::pickTruth),
    DOUBLE_DARE(GameMode::pickDare);

    private final Function<PlayerEntity, ITruthOrDare> truthPicker, darePicker;

    GameMode(Function<PlayerEntity, ITruthOrDare> truthPicker, Function<PlayerEntity, ITruthOrDare> darePicker) {
        this.truthPicker = truthPicker;
        this.darePicker = darePicker;
    }

    GameMode(Function<PlayerEntity, ITruthOrDare> picker) {
        this.truthPicker = picker;
        this.darePicker = picker;
    }

    public Pair<ITruthOrDare, ITruthOrDare> pickTruthsOrDares(PlayerEntity player) {
        return new Pair<>(this.truthPicker.apply(player), this.darePicker.apply(player));
    }

    private static ITruthOrDare pickTruth(PlayerEntity player) {
        return TruthOrDareRegistry.getRandomApplicableTruth(player);
    }

    private static ITruthOrDare pickDare(PlayerEntity player) {
        return TruthOrDareRegistry.getRandomApplicableDare(player);
    }
}
