package dungeon;

// --- LIBS ---
import characters.Character;
import characters.CharacterType;
import encounter.EncounterDetector;
import encounter.EncounterRunner;
import encounter.FightSession;
import enemy.EnemyGroup;
import enemy.EnemyGroupPlacer;
import input.ConsoleInputStream;
import input.KeyReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import map.Cell;
import map.generation.FloorGenerator;
import map.generation.GeneratedFloor;
import map.generation.Room;
import player.Avatar;
import player.PlayerSpawner;
import screen.FightScreenDrawer;
import screen.TerminalScreen;
import screen.TextPainter;

/**
 * The dungeon game: generates one floor, puts the party's avatar in the first
 * room and one enemy group in the middle of every other room, and lets the player
 * walk on the map with W A S D, the arrow keys or H J K L. Q quits. When the avatar
 * steps into the zone of an enemy group a fight starts, played with menus. The
 * party has one member of each class for now, and its health is kept from one
 * fight to the next.
 * <p>
 * With ANSI codes the keys are read one by one with no Enter. Without them (the
 * console of Eclipse, for example) the map is printed as plain text and every key
 * must be followed by Enter.
 */
public final class DungeonGame {
    // --- GLOBAL VARS ---
    private static final int FLOOR_INDEX = 0;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private DungeonGame() {
    }

    // --- FUNCS ---
    /**
     * Generates the floor, puts the avatar and the enemy groups on it, and runs the
     * walk until the player quits or the party falls.
     */
    public static void play(boolean useAnsiCodes) {
        Optional<GeneratedFloor> generatedFloor = FloorGenerator.generateFloor(FLOOR_INDEX);

        if (generatedFloor.isEmpty()) {
            System.out.println("The first room fitted nowhere.");
            return;
        }

        Cell[][] mapGrid = generatedFloor.get().mapGrid();
        List<Room> rooms = generatedFloor.get().rooms();
        Avatar avatar = PlayerSpawner.spawnInMiddleOfRoom(mapGrid, rooms.get(0));
        InputStream keyboard = useAnsiCodes ? new ConsoleInputStream() : System.in;
        KeyReader keyReader = new KeyReader(keyboard);
        TerminalScreen terminalScreen = new TerminalScreen(useAnsiCodes);
        EncounterRunner encounterRunner = createEncounterRunner(mapGrid, rooms, keyReader, terminalScreen);

        keyReader.setLineBreakConfirms(useAnsiCodes);
        try {
            new MapWalkSession(mapGrid, avatar, terminalScreen, keyReader, encounterRunner, encounterRunner).run();
        } finally {
            closeKeyboard(keyboard);
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Puts the enemy groups on the map and builds what turns a step next to one of
     * them into a fight of the party against it.
     */
    private static EncounterRunner createEncounterRunner(Cell[][] mapGrid, List<Room> rooms, KeyReader keyReader,
            TerminalScreen terminalScreen) {
        List<EnemyGroup> enemyGroups = EnemyGroupPlacer.placeOneGroupInEachRoomExceptFirst(mapGrid, rooms);
        FightSession fightSession = new FightSession(createParty(), keyReader,
                new FightScreenDrawer(new TextPainter(terminalScreen.usesAnsiCodes())), terminalScreen);

        return new EncounterRunner(mapGrid, new EncounterDetector(enemyGroups), fightSession);
    }

    /**
     * Creates the party: one member of each class, made with the CharacterType of
     * the characters package. The names are placeholders, the real party comes
     * from the difficulty (easy 5, medium 3, hard 1) and from what the player
     * chooses.
     */
    private static List<Character> createParty() {
        return List.of(CharacterType.HUMAN.create("Aria"), CharacterType.ELF.create("Bruno"),
                CharacterType.DWARF.create("Carla"), CharacterType.WIZARD.create("Dara"));
    }

    /**
     * Closes the keyboard, which gives the terminal its normal mode back. When it
     * cannot, the shutdown hook of the terminal still restores it at exit.
     */
    private static void closeKeyboard(InputStream keyboard) {
        try {
            keyboard.close();
        } catch (IOException unclosableKeyboard) {
            System.err.println("The terminal could not be set back: " + unclosableKeyboard.getMessage());
        }
    }
}
