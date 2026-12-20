package player;

// --- LIBS ---
import helpers.ansi.GlyphFormat;
import helpers.interfaces.IGetFormat;
import map.GridPosition;
import map.MapProblemLog;
import screen.ColorPalette;

/**
 * A simple player: it only knows where it stands and how it looks. It does not
 * move itself, the PlayerMover moves it and keeps the map in step with its
 * position. This is a stand-in until the real player exists.
 */
public class Avatar implements IGetFormat {
    // --- GLOBAL VARS ---
    private static final String PLAYER_GLYPH = "@";
    private final GlyphFormat format = new GlyphFormat(PLAYER_GLYPH, ColorPalette.PLAYER_FOREGROUND);
    private GridPosition position;

    // --- CONSTRUCTORS ---
    /**
     * Creates a player that stands on the given position. It does not put the
     * player on the map, the PlayerSpawner does.
     *
     * @throws IllegalArgumentException if the position is null
     */
    public Avatar(GridPosition startingPosition) {
        if (startingPosition == null) {
            throw MapProblemLog.logRejectedArgument(Avatar.class, "No starting position was assigned to the avatar");
        }
        this.position = startingPosition;
    }

    // --- FUNCS ---
    /**
     * Returns how the player looks on the map.
     */
    @Override
    public GlyphFormat getFormat() {
        return this.format;
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the position where the player stands.
     */
    public GridPosition getPosition() {
        return this.position;
    }

    /**
     * Sets the position where the player stands. Only the PlayerMover calls it,
     * after it has moved the player on the map.
     *
     * @throws IllegalArgumentException if the position is null
     */
    public void setPosition(GridPosition position) {
        if (position == null) {
            throw MapProblemLog.logRejectedArgument(Avatar.class, "No position was assigned to the player");
        }
        this.position = position;
    }
}
