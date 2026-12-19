package demo;

// --- LIBS ---
import characters.Character;
import characters.Dwarf;
import characters.Elf;
import characters.Human;
import characters.Wizard;
import encounter.EncounterDetector;
import encounter.EncounterRunner;
import encounter.FightSession;
import enemy.EnemyGroup;
import enemy.EnemyGroupPlacer;
import input.KeyReader;
import java.util.List;
import java.util.Optional;
import map.Cell;
import map.generation.FloorGenerator;
import map.generation.GeneratedFloor;
import map.generation.Room;
import player.Player;
import player.PlayerSpawner;
import screen.FightScreenDrawer;
import screen.TerminalScreen;

/**
 * Test script: generates one floor, puts a simple player in the first room, an
 * enemy group in the middle of every other room, and lets you walk on the map
 * with W A S D, the arrow keys or H J K L. Q quits. When you step into the zone
 * of an enemy group a fight starts, played with menus. The party has one member
 * of each class for now, and its health is kept from one fight to the next.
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
    /**
     * Generates the floor, puts the player and the enemy groups on it, and runs the walk.
     */
    public static void main(String[] arguments) {
        int floorIndex = readNumberArgument(arguments, 0, DEFAULT_FLOOR_INDEX);
        boolean useAnsiCodes = !isArgumentEqualTo(arguments, 1, PLAIN_MODE_WORD);

        Optional<GeneratedFloor> generatedFloor = FloorGenerator.generateFloor(floorIndex);

        if (generatedFloor.isEmpty()) {
            System.out.println("The first room fitted nowhere.");
            return;
        }

        Cell[][] cellGrid = generatedFloor.get().cellGrid();
        List<Room> rooms = generatedFloor.get().rooms();
        Player player = PlayerSpawner.spawnInMiddleOfRoom(cellGrid, rooms.get(0));
        KeyReader keyReader = new KeyReader(System.in);
        TerminalScreen terminalScreen = new TerminalScreen(useAnsiCodes);
        EncounterRunner encounterRunner = createEncounterRunner(cellGrid, rooms, keyReader, terminalScreen);

        new MapWalkSession(cellGrid, player, terminalScreen, keyReader, encounterRunner, encounterRunner).run();
    }

    // --- HELPER FUNCS ---
    /**
     * Puts the enemy groups on the map and builds what turns a step next to one of
     * them into a fight of the party against it.
     */
    private static EncounterRunner createEncounterRunner(Cell[][] cellGrid, List<Room> rooms, KeyReader keyReader,
            TerminalScreen terminalScreen) {
        List<EnemyGroup> enemyGroups = EnemyGroupPlacer.placeOneGroupInEachRoomExceptFirst(cellGrid, rooms);
        FightSession fightSession = new FightSession(createParty(), keyReader, new FightScreenDrawer(), terminalScreen);

        return new EncounterRunner(cellGrid, new EncounterDetector(enemyGroups), fightSession);
    }

    /**
     * Creates the party: one member of each class. The names and the classes are
     * placeholders, the real party comes from the difficulty (easy 5, medium 3,
     * hard 1) and from what the player chooses.
     */
    private static List<Character> createParty() {
        return List.of(new Human("Aria"), new Elf("Bruno"), new Dwarf("Carla"), new Wizard("Dara"));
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
     * Returns true if the argument at the index exists and is exactly the word.
     */
    private static boolean isArgumentEqualTo(String[] arguments, int index, String word) {
        if (index >= arguments.length) {
            return false;
        }
        return arguments[index].equals(word);
    }
}
