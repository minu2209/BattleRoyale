package demo;

// --- LIBS ---
import map.Cell;
import map.generation.MapGenerationSettings;
import map.generation.MapGenerator;
import player.Player;
import player.PlayerSpawner;

/**
 * Test script: generates one floor, puts a simple player in the first room and
 * lets you walk on the map with W A S D, the arrow keys or H J K L. Q quits.
 * <p>
 * Arguments, both optional: the floor index (default 0), and the word plain to
 * draw without ANSI codes, which is needed in consoles that do not understand
 * them, like the one of Eclipse. Without raw mode (Windows, Eclipse) every key
 * must be followed by Enter.
 */
public class MapWalkDemo {
    // --- GLOBAL VARS ---
    private static final int DEFAULT_FLOOR_INDEX = 0;
    private static final String PLAIN_MODE_WORD = "plain";

    // --- FUNCS ---
    public static void main(String[] arguments) {
        int floorIndex = readNumberArgument(arguments, 0, DEFAULT_FLOOR_INDEX);
        boolean useAnsiCodes = !isArgumentEqualTo(arguments, 1, PLAIN_MODE_WORD);

        Cell[][] cellGrid = new Cell[MapGenerationSettings.GRID_SIZE][MapGenerationSettings.GRID_SIZE];
        MapGenerator mapGenerator = new MapGenerator(cellGrid, floorIndex);

        if (!mapGenerator.placeFirstRoom()) {
            System.out.println("The first room fitted nowhere.");
            return;
        }
        while (mapGenerator.addNextRoom()) {
            // Each call adds one hallway and room, until no more fit or the limit is reached.
        }
        Player player = PlayerSpawner.spawnInMiddleOfRoom(cellGrid, mapGenerator.getRooms().get(0));

        new MapWalkSession(cellGrid, player, useAnsiCodes).run();
    }

    // --- HELPER FUNCS ---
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

    private static boolean isArgumentEqualTo(String[] arguments, int index, String word) {
        if (index >= arguments.length) {
            return false;
        }
        return arguments[index].equals(word);
    }
}
