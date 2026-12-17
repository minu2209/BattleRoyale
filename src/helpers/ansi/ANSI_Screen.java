package helpers.ansi;

/**
 * Escape sequences that control the terminal display: the cursor, erasing and
 * the screen mode. None of them changes how a glyph looks. Never instantiated.
 */
public final class ANSI_Screen {
    // --- GLOBAL VARS ---
    /**
     * Moves the cursor to the top-left corner. Each frame is drawn from here, so
     * the screen is never cleared between frames, which would flicker.
     */
    public static final String CURSOR_HOME = ANSI_Control.CSI + "H";
    /**
     * Hides the cursor, so it does not blink over the map while drawing.
     */
    public static final String HIDE_CURSOR = ANSI_Control.CSI + "?25l";
    /**
     * Shows the cursor again. Must be sent on exit.
     */
    public static final String SHOW_CURSOR = ANSI_Control.CSI + "?25h";
    /**
     * Erases the whole screen.
     */
    public static final String CLEAR_SCREEN = ANSI_Control.CSI + "2J";
    /**
     * Erases from the cursor to the end of the line.
     */
    public static final String ERASE_LINE = ANSI_Control.CSI + "K";
    /**
     * Moves the cursor to the start of the next line.
     */
    public static final String NEXT_LINE = ANSI_Control.CSI + "1E";
    /**
     * Switches to the alternate screen, so the player's terminal history is kept
     * untouched.
     */
    public static final String ENTER_ALT_SCREEN = ANSI_Control.CSI + "?1049h";
    /**
     * Goes back to the normal screen. Must be sent on exit.
     */
    public static final String LEAVE_ALT_SCREEN = ANSI_Control.CSI + "?1049l";

    // --- CONSTRUCTORS ---
    private ANSI_Screen() {
    }
}
