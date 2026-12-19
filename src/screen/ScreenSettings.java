package screen;

// --- LIBS ---
import helpers.ansi.BackgroundColor;

/**
 * The numbers that decide how much of the map fits on the screen. They are
 * constants so they are changed in one place. It has no instances.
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

    /**
     * The background of the cells that are inside the zone of an enemy group.
     * TODO: the shade of red is a placeholder, choose it yourself.
     */
    public static final BackgroundColor DANGER_ZONE_BACKGROUND = BackgroundColor.rgb(110, 0, 0);

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds constants.
     */
    private ScreenSettings() {
    }
}
