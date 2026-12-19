package screen;

// --- LIBS ---
import map.Cell;
import map.GridPosition;

/**
 * Builds the page of the walk on the map, which is the map around the player with
 * a status line under it, and shows it on the terminal screen.
 */
public class WalkScreenPrinter {
    // --- GLOBAL VARS ---
    private final FrameDrawer frameDrawer;
    private final TerminalScreen terminalScreen;

    // --- CONSTRUCTORS ---
    /**
     * Creates a printer for the map in the grid, which paints the danger zones the
     * checker points out.
     */
    public WalkScreenPrinter(Cell[][] cellGrid, TerminalScreen terminalScreen, IDangerZoneChecker dangerZoneChecker) {
        this.frameDrawer = new FrameDrawer(cellGrid, terminalScreen.usesAnsiCodes(), dangerZoneChecker);
        this.terminalScreen = terminalScreen;
    }

    // --- FUNCS ---
    /**
     * Shows the map around the player, and under it the position and a help line.
     */
    public void showFrame(GridPosition playerPosition, String helpText) {
        String frame = this.frameDrawer.buildFrame(playerPosition);
        String statusLine = "Position: " + playerPosition.x() + ", " + playerPosition.y() + "   " + helpText
                + ScreenSettings.LINE_BREAK;

        this.terminalScreen.showFromTop(frame + statusLine);
    }
}
