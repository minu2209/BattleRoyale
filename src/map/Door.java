package map;

// --- LIBS ---
import helpers.ansi.GlyphFormat;

/**
 * One cell of a door. The player can always walk on it. It is closed until the
 * player walks on it, and then it shows the open glyph.
 */
public class Door extends Cell {
    // --- GLOBAL VARS ---
    private DoorState currentState = DoorState.CLOSED;

    /**
     * What a door can be, and how each state looks. Every door in the same state
     * shares the same GlyphFormat, so it must only be read, never changed.
     */
    public enum DoorState {
        // TODO: pick the glyphs and colours of each state, they are yours to choose.
        CLOSED("+"), // placeholder
        OPEN("'"); // placeholder

        private final GlyphFormat format;

        /**
         * Creates a door state with the glyph that is drawn for it.
         */
        DoorState(String glyph) {
            this.format = new GlyphFormat(glyph);
        }

        /**
         * Returns the glyph format drawn for this state.
         */
        public GlyphFormat getFormat() {
            return this.format;
        }
    }

    // --- CONSTRUCTORS ---
    /**
     * Creates a closed, walkable door cell.
     */
    public Door() {
        super(true);
    }

    // --- FUNCS ---
    /**
     * Returns the terrain look of the door in its current state.
     */
    @Override
    public GlyphFormat getFormat() {
        return this.currentState.getFormat();
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns true if the door is open.
     */
    public boolean isOpen() {
        return this.currentState == DoorState.OPEN;
    }

    /**
     * Opens the door, so it shows the open glyph.
     */
    public void open() {
        this.currentState = DoorState.OPEN;
    }

    /**
     * Closes the door, so it shows the closed glyph.
     */
    public void close() {
        this.currentState = DoorState.CLOSED;
    }
}
