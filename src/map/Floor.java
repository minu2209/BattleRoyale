package map;

// --- LIBS ---
import helpers.ansi.GlyphFormat;

/**
 * A floor cell: the inside of a room or a hallway. It has no glyph of its own,
 * only a background colour, so whatever stands on it is drawn over that colour.
 * Its listeners are the enemies whose zone includes it.
 */
public class Floor extends Cell {
    // --- GLOBAL VARS ---
    // TODO: pick the background colour constant for the floor, it is yours to choose.
    private static final String FLOOR_GLYPH = " "; // a blank: the floor is only a background
    private final GlyphFormat format = new GlyphFormat(FLOOR_GLYPH);

    // --- CONSTRUCTORS ---
    /**
     * Creates a walkable floor cell with the default floor look.
     */
    public Floor() {
        super(true);
    }

    // --- FUNCS ---
    /**
     * Returns the terrain look of a floor: a blank.
     */
    @Override
    public GlyphFormat getFormat() {
        return this.format;
    }
}
