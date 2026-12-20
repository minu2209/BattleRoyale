package screen;

// --- LIBS ---
/**
 * The numbers that decide how much of the map fits on the screen. They are
 * constants so they are changed in one place. The colours are in ColorPalette.
 * It has no instances.
 */
public final class ScreenSettings {
    // --- GLOBAL VARS ---
    /**
     * How many map cells wide the screen shows. Each cell takes two columns of
     * text, see CELL_SEPARATOR, so the screen needs twice this many columns.
     */
    public static final int VIEWPORT_WIDTH_IN_CELLS = 41;
    /**
     * How many map cells high the screen shows. The screen needs this many rows
     * plus one for the status line.
     */
    public static final int VIEWPORT_HEIGHT_IN_CELLS = 25;
    /**
     * Printed after every glyph, so a cell is two columns wide and the map is not
     * squashed, because a terminal character is about twice as tall as wide.
     */
    public static final String CELL_SEPARATOR = " ";
    public static final String LINE_BREAK = "\n";

    // TODO: every glyph of the map is plain ASCII (# + ' . @ E), so any monospace font draws it. If fancier glyphs
    // (box drawing, symbols) are used one day, add a fallback to ASCII for terminals whose font does not have them.

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds constants.
     */
    private ScreenSettings() {
    }
}
