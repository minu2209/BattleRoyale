package map;

// --- LIBS ---
import helpers.ansi.GlyphFormat;

/**
 * One cell of a wall. It is not the WallLine, which is a whole side of a room
 * and builds many of these. The player can never step on it.
 */
public class Wall extends Cell {
    // --- GLOBAL VARS ---
    // TODO: pick the glyph, its colour and the background colour constants for the wall, they are yours to choose.
    private static final String WALL_GLYPH = "#"; // placeholder
    private final GlyphFormat format = new GlyphFormat(WALL_GLYPH);

    // --- CONSTRUCTORS ---
    /**
     * Creates a wall cell with the default wall look.
     */
    public Wall() {
        super(false);
    }

    // --- FUNCS ---
    /**
     * Returns the terrain look of a wall.
     */
    @Override
    public GlyphFormat getFormat() {
        return this.format;
    }
}
