package map.generation;

// --- LIBS ---
import helpers.ansi.ANSI_Screen;
import map.Cell;
import map.Door;
import map.Floor;
import map.Wall;

/**
 * Test script: generates one floor and shows the map growing, one hallway and room
 * at a time. It is a debug view, not the game's look: it draws a wall as #, a door
 * as + and a floor as a dot, and prints each cell twice as wide so the map is not
 * squashed.
 * <p>
 * Arguments, all optional: the floor index (default 0), the pause between steps in
 * milliseconds (default 400), and the word plain to print every step one under the
 * other instead of redrawing, which is needed in consoles that do not understand
 * ANSI codes, like the one of Eclipse.
 */
public class MapGenerationDemo {
    // --- GLOBAL VARS ---
    private static final int DEFAULT_FLOOR_INDEX = 0;
    private static final int DEFAULT_PAUSE_IN_MILLISECONDS = 400;
    private static final String PLAIN_MODE_WORD = "plain";
    private static final String EMPTY_CELL_GLYPH = " ";
    private static final String WALL_GLYPH = "#";
    private static final String DOOR_GLYPH = "+";
    private static final String FLOOR_GLYPH = ".";
    private static final String CELL_SEPARATOR = " ";

    // --- FUNCS ---
    /**
     * Runs the demo that draws the generation of a floor on the terminal.
     */
    public static void main(String[] arguments) {
        int floorIndex = readNumberArgument(arguments, 0, DEFAULT_FLOOR_INDEX);
        int pauseInMilliseconds = readNumberArgument(arguments, 1, DEFAULT_PAUSE_IN_MILLISECONDS);
        boolean isPlainMode = isArgumentEqualTo(arguments, 2, PLAIN_MODE_WORD);

        Cell[][] cellGrid = new Cell[MapGenerationSettings.GRID_SIZE][MapGenerationSettings.GRID_SIZE];
        MapGenerator mapGenerator = new MapGenerator(cellGrid, floorIndex);

        if (!isPlainMode) {
            System.out.print(ANSI_Screen.CLEAR_SCREEN);
        }
        if (!mapGenerator.placeFirstRoom()) {
            System.out.println("The first room fitted nowhere.");
            return;
        }
        showStep(cellGrid, mapGenerator, isPlainMode, pauseInMilliseconds);
        while (mapGenerator.addNextRoom()) {
            showStep(cellGrid, mapGenerator, isPlainMode, pauseInMilliseconds);
        }
        System.out.println("Done: " + mapGenerator.getRooms().size() + " rooms on floor " + floorIndex + ".");
    }

    // --- HELPER FUNCS ---
    /**
     * Prints the grid with the number of rooms, then waits.
     */
    private static void showStep(Cell[][] cellGrid, MapGenerator mapGenerator, boolean isPlainMode,
            int pauseInMilliseconds) {
        String frame = buildFrame(cellGrid) + "Rooms: " + mapGenerator.getRooms().size() + "\n";

        if (isPlainMode) {
            System.out.println(frame);
        } else {
            System.out.print(ANSI_Screen.CURSOR_HOME + frame);
        }
        pause(pauseInMilliseconds);
    }

    /**
     * Builds the text of the grid, the highest y first because y points up.
     */
    private static String buildFrame(Cell[][] cellGrid) {
        StringBuilder frame = new StringBuilder();

        for (int rowIndex = cellGrid[0].length - 1; rowIndex >= 0; rowIndex--) {
            for (int columnIndex = 0; columnIndex < cellGrid.length; columnIndex++) {
                frame.append(findGlyphOf(cellGrid[columnIndex][rowIndex])).append(CELL_SEPARATOR);
            }
            frame.append("\n");
        }
        return frame.toString();
    }

    /**
     * Returns the glyph that shows the given cell on the screen.
     */
    private static String findGlyphOf(Cell cell) {
        if (cell instanceof Wall) {
            return WALL_GLYPH;
        }
        if (cell instanceof Door) {
            return DOOR_GLYPH;
        }
        if (cell instanceof Floor) {
            return FLOOR_GLYPH;
        }
        return EMPTY_CELL_GLYPH;
    }

    /**
     * Waits the given number of milliseconds between two frames.
     */
    private static void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException interruption) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Returns the argument at the index as a number, or the default when it is
     * missing or is not a number.
     */
    private static int readNumberArgument(String[] arguments, int index, int defaultNumber) {
        if (index >= arguments.length) {
            return defaultNumber;
        }
        try {
            return Integer.parseInt(arguments[index]);
        } catch (NumberFormatException notANumber) {
            return defaultNumber;
        }
    }

    /**
     * Checks that the argument at the index is the given word.
     */
    private static boolean isArgumentEqualTo(String[] arguments, int index, String word) {
        if (index >= arguments.length) {
            return false;
        }
        return arguments[index].equals(word);
    }
}
