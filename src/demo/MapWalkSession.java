package demo;

// --- LIBS ---
import helpers.ansi.ANSI_Screen;
import helpers.enums.Direction;
import input.KeyReader;
import input.PlayerKey;
import input.RawTerminal;
import java.util.Map;
import map.Cell;
import player.Player;
import player.PlayerMover;
import screen.FrameDrawer;

/**
 * Lets the player walk on a finished map: it shows a frame, waits for a key,
 * moves the player and shows the frame again, until Q is pressed. It sets the
 * terminal up when it starts and puts it back when it ends. The real game loop
 * will be the Partida, this is a stand-in so the map can be walked on.
 */
public class MapWalkSession {
    // --- GLOBAL VARS ---
    private static final Map<PlayerKey, Direction> DIRECTION_OF_KEY = Map.of(
            PlayerKey.UP, Direction.NORTH,
            PlayerKey.DOWN, Direction.SOUTH,
            PlayerKey.LEFT, Direction.WEST,
            PlayerKey.RIGHT, Direction.EAST);
    private static final String HELP_TEXT = "Move: W A S D, arrows or H J K L. Quit: Q.";
    private final Player player;
    private final PlayerMover playerMover;
    private final FrameDrawer frameDrawer;
    private final KeyReader keyReader;
    private final boolean useAnsiCodes;

    // --- CONSTRUCTORS ---
    public MapWalkSession(Cell[][] cellGrid, Player player, boolean useAnsiCodes) {
        this.player = player;
        this.useAnsiCodes = useAnsiCodes;
        this.playerMover = new PlayerMover(cellGrid, player);
        this.frameDrawer = new FrameDrawer(cellGrid, useAnsiCodes);
        this.keyReader = new KeyReader(System.in);
    }

    // --- FUNCS ---
    /**
     * Runs the session until the player presses Q or the input ends. The terminal
     * is always put back, also if something fails in the middle.
     */
    public void run() {
        RawTerminal rawTerminal = new RawTerminal();

        rawTerminal.tryEnableRawMode();
        startScreen();
        try {
            walkUntilQuit();
        } finally {
            rawTerminal.restore();
            finishScreen();
        }
    }

    // --- HELPER FUNCS ---
    private void walkUntilQuit() {
        drawFrame();
        PlayerKey key = this.keyReader.readNextKey();

        while (key != PlayerKey.QUIT) {
            if (hasPlayerMovedWith(key)) {
                drawFrame();
            }
            key = this.keyReader.readNextKey();
        }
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

    private void drawFrame() {
        String frame = this.frameDrawer.buildFrame(this.player.getPosition());
        String statusLine = "Position: " + this.player.getPosition().x() + ", " + this.player.getPosition().y()
                + "   " + HELP_TEXT + "\n";

        if (this.useAnsiCodes) {
            System.out.print(ANSI_Screen.CURSOR_HOME + frame + statusLine + ANSI_Screen.ERASE_LINE);
        } else {
            System.out.print(frame + statusLine + "\n");
        }
        System.out.flush();
    }

    private void startScreen() {
        if (this.useAnsiCodes) {
            System.out.print(ANSI_Screen.ENTER_ALT_SCREEN + ANSI_Screen.HIDE_CURSOR + ANSI_Screen.CLEAR_SCREEN);
            System.out.flush();
        }
    }

    private void finishScreen() {
        if (this.useAnsiCodes) {
            System.out.print(ANSI_Screen.SHOW_CURSOR + ANSI_Screen.LEAVE_ALT_SCREEN);
            System.out.flush();
        }
        System.out.println("You left the map.");
    }
}
