package yeelp.truthordare.model;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

/**
 * The root of the Truth or Dare hierarchy. All Truths or Dares implement this interface.
 *
 * @author Yeelp
 */
public interface ITruthOrDare {

    /**
     * Get the name of this Truth or Dare.
     *
     * @return the internal name.
     */
    String getName();

    /**
     * Get the display name of this Truth or Dare. The default implementation just capitalizes the first letter of {@link #getName()}.
     * Implementors should override this with the correct display name with this Truth or Dare has more than one word.
     *
     * @return The display name of this Truth or Dare.
     */
    default String getDisplayName() {
        return Character.toTitleCase(this.getName().charAt(0)) + this.getName().substring(1);
    }

    /**
     * Get a description of what this Truth or Dare does.
     *
     * @return The description.
     */
    String getDescription();

    /**
     * If this Truth or Dare relies on callbacks (from those injected via mixins), then those callbacks should be registered here.
     * This method will only be called once.
     */
    void registerCallbacks();

    /**
     * Write this Truth or Dare to NBT.
     *
     * @return an {@link NbtCompound} containing the serialized data of this Truth or Dare.
     */
    NbtCompound writeToNbt();

    /**
     * Read data from NBT to update the state of this Truth or Dare.
     *
     * @param nbt NBT to read from.
     */
    void readFromNbt(NbtCompound nbt);

    /**
     * The remaining duration of this Truth or Dare.
     *
     * @return the remaining duration.
     */
    int durationRemaining();

    /**
     * Tick this Truth or Dare
     *
     * @param player the player under the effects of this Truth or Dare.
     */
    void tick(PlayerEntity player);

    /**
     * Is this Truth or Dare applicable to the player? only applicable Truths or Dares are applied to a player.
     *
     * @param player The player to check.
     * @return {@code true} if the Truth or Dare can be applied to the player, {@code false} if not.
     */
    boolean applicable(PlayerEntity player);

    /**
     * Is this Truth or Dare a truth?
     *
     * @return {@code true} if this Truth or Dare is a truth.
     */
    boolean isTruth();

    /**
     * Is this Truth or Dare a dare?
     *
     * @return {@code true} if this Truth or Dare is a dare; which is to also say, it is not a truth.
     */
    default boolean isDare() {
        return !this.isTruth();
    }

    /**
     * Apply this Truth or Dare to a player.
     *
     * @param player The player to apply this Truth or Dare to.
     */
    void apply(PlayerEntity player);

    /**
     * End this Truth or Dare on a player.
     *
     * @param player The player to end this Truth or Dare on.
     */
    void end(PlayerEntity player);
}
