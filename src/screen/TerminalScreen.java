package screen;

// --- LIBS ---
import helpers.ansi.ANSI_Screen;

/**
 * The terminal the game is shown on. It is the one place that knows how to switch
 * to the alternate screen, wipe it and print a page from the top, with ANSI codes
 * or, in consoles that do not understand them (like the one of Eclipse), as plain
 * text. The map and the fight screens both print through it.
 */
public class TerminalScreen {
    // --- GLOBAL VARS ---
    private final boolean useAnsiCodes;

    // --- CONSTRUCTORS ---
    /**
     * Creates a screen that uses ANSI codes, or only plain text when they are off.
     */
    public TerminalScreen(boolean useAnsiCodes) {
        this.useAnsiCodes = useAnsiCodes;
    }

    // --- FUNCS ---
    /**
     * Switches to the alternate screen, hides the cursor and wipes the screen.
     * Does nothing without ANSI codes.
     */
    public void enterAlternateScreen() {
        if (this.useAnsiCodes) {
            System.out.print(ANSI_Screen.ENTER_ALT_SCREEN + ANSI_Screen.HIDE_CURSOR + ANSI_Screen.CLEAR_SCREEN);
            System.out.flush();
        }
    }

    /**
     * Shows the cursor and goes back to the normal screen. Does nothing without
     * ANSI codes.
     */
    public void leaveAlternateScreen() {
        if (this.useAnsiCodes) {
            System.out.print(ANSI_Screen.SHOW_CURSOR + ANSI_Screen.LEAVE_ALT_SCREEN);
            System.out.flush();
        }
    }

    /**
     * Wipes the whole screen. Needed when the next page has other lines than the
     * last one. Does nothing without ANSI codes.
     */
    public void wipe() {
        if (this.useAnsiCodes) {
            System.out.print(ANSI_Screen.CLEAR_SCREEN);
        }
    }

    /**
     * Prints a page from the top left of the screen, and erases what the page
     * before left to the right of its last line. Without ANSI codes it prints the
     * text and a line break.
     */
    public void showFromTop(String pageText) {
        if (this.useAnsiCodes) {
            System.out.print(ANSI_Screen.CURSOR_HOME + pageText + ANSI_Screen.ERASE_LINE);
        } else {
            System.out.print(pageText + ScreenSettings.LINE_BREAK);
        }
        System.out.flush();
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns true if the screen draws with ANSI codes.
     */
    public boolean usesAnsiCodes() {
        return this.useAnsiCodes;
    }
}
