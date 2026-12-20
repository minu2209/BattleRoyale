package map;

// --- LIBS ---
import helpers.ansi.GlyphFormat;
import screen.ColorPalette;

/**
 * One cell of a wall. It is not the WallLine, which is a whole side of a room
 * and builds many of these. The player can never step on it.
 */
public class Wall extends Cell {
    // --- GLOBAL VARS ---
    private static final String WALL_GLYPH = "#";
    private final GlyphFormat format = new GlyphFormat(WALL_GLYPH, ColorPalette.WALL_FOREGROUND);

    // --- CONSTRUCTORS ---
    /**
     * Creates a wall cell with the default wall look.
     */
    public Wall() {
        super(ColorPalette.WALL_BACKGROUND, false);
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
