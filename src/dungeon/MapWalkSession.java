package dungeon;

// --- LIBS ---
import encounter.EncounterResult;
import encounter.IEncounterHandler;
import helpers.enums.Direction;
import input.KeyReader;
import input.PlayerKey;
import java.util.Map;
import map.Cell;
import player.Avatar;
import player.PlayerMover;
import screen.IDangerZoneChecker;
import screen.TerminalScreen;
import screen.WalkScreenPrinter;

/**
 * Lets the player walk on a finished map: it shows a frame, waits for a key,
 * moves the player and shows the frame again, until Q is pressed. After every
 * step it asks the encounter handler whether something happens there, like a
 * fight, and walks on, or stops, depending on the answer. It switches to the
 * alternate screen when it starts and back when it ends. How the keys are read
 * (raw or with Enter) is decided by whoever gives it the key reader.
 */
public class MapWalkSession {
    // --- GLOBAL VARS ---
    private static final Map<PlayerKey, Direction> DIRECTION_OF_KEY = Map.of(
            PlayerKey.UP, Direction.NORTH,
            PlayerKey.DOWN, Direction.SOUTH,
            PlayerKey.LEFT, Direction.WEST,
            PlayerKey.RIGHT, Direction.EAST);
    private static final String HELP_TEXT = "Move: W A S D, arrows or H J K L. Quit: Q.";
    private static final String DEFAULT_END_MESSAGE = "You left the map.";
    private static final String DEFEAT_END_MESSAGE = "The whole party fell. Game over.";
    private final Avatar player;
    private final PlayerMover playerMover;
    private final TerminalScreen terminalScreen;
    private final WalkScreenPrinter screenPrinter;
    private final KeyReader keyReader;
    private final IEncounterHandler encounterHandler;
    private String endMessage = DEFAULT_END_MESSAGE;

    // --- CONSTRUCTORS ---
    /**
     * Creates a session on a finished map. The key reader is given from outside
     * because the fights read keys from the same keyboard. The danger zone checker
     * says which cells are painted as the zone of an enemy group.
     */
    public MapWalkSession(Cell[][] mapGrid, Avatar player, TerminalScreen terminalScreen, KeyReader keyReader,
            IEncounterHandler encounterHandler, IDangerZoneChecker dangerZoneChecker) {
        this.player = player;
        this.playerMover = new PlayerMover(mapGrid, player);
        this.terminalScreen = terminalScreen;
        this.screenPrinter = new WalkScreenPrinter(mapGrid, terminalScreen, dangerZoneChecker);
        this.keyReader = keyReader;
        this.encounterHandler = encounterHandler;
    }

    // --- FUNCS ---
    /**
     * Runs the session until the player presses Q, the input ends or the game is
     * lost. The screen is always put back, also if something fails in the middle.
     */
    public void run() {
        this.terminalScreen.enterAlternateScreen();
        try {
            walkUntilQuit();
        } finally {
            this.terminalScreen.leaveAlternateScreen();
            System.out.println(this.endMessage);
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Draws the first frame and then reads keys one by one until the walk must end.
     */
    private void walkUntilQuit() {
        boolean isStillWalking = true;

        drawFrame();
        while (isStillWalking) {
            PlayerKey key = this.keyReader.readNextKey();

            isStillWalking = keepWalkingAfter(key);
        }
    }

    /**
     * Reacts to one key. Returns false when the walk must end: the player quit, or
     * the step led to a fight that ended the game.
     */
    private boolean keepWalkingAfter(PlayerKey key) {
        if (key == PlayerKey.QUIT) {
            return false;
        }
        if (!hasPlayerMovedWith(key)) {
            return true;
        }
        EncounterResult encounterResult = this.encounterHandler.handleStepTo(this.player.getPosition());

        return continueAfterEncounter(encounterResult);
    }

    /**
     * After a won fight the fight screen is still on the terminal, so it is wiped
     * before the map is drawn again.
     */
    private boolean continueAfterEncounter(EncounterResult encounterResult) {
        if (encounterResult == EncounterResult.QUIT_REQUESTED) {
            return false;
        }
        if (encounterResult == EncounterResult.PARTY_LOST) {
            this.endMessage = DEFEAT_END_MESSAGE;
            return false;
        }
        if (encounterResult == EncounterResult.PARTY_WON) {
            this.terminalScreen.wipe();
        }
        drawFrame();
        return true;
    }

    /**
     * Moves the player if the key is a movement key and the way is free. Returns
     * true only if the player moved.
     */
    private boolean hasPlayerMovedWith(PlayerKey key) {
        Direction direction = DIRECTION_OF_KEY.get(key);

        if (direction == null) {
            return false;
        }
        return this.playerMover.tryMoveInDirection(direction);
    }

    /**
     * Draws the map around the player with the help line under it.
     */
    private void drawFrame() {
        this.screenPrinter.showFrame(this.player.getPosition(), HELP_TEXT);
    }
}
