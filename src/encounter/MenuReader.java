package encounter;

// --- LIBS ---
import combat.FightAbandonedException;
import input.KeyReader;
import input.PlayerKey;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.IntFunction;
import screen.TerminalScreen;

/**
 * Lets the player move a cursor over a list of lines and pick one. It shows the
 * page each time the cursor moves, and it does not know what the lines are: the
 * caller gives the function that builds the page for a cursor position.
 * UP and LEFT move the cursor up, DOWN and RIGHT move it down, and it wraps
 * around at both ends.
 */
public class MenuReader {
    // --- GLOBAL VARS ---
    private static final Set<PlayerKey> KEYS_THAT_MOVE_UP = Set.of(PlayerKey.UP, PlayerKey.LEFT);
    private static final Set<PlayerKey> KEYS_THAT_MOVE_DOWN = Set.of(PlayerKey.DOWN, PlayerKey.RIGHT);
    private final KeyReader keyReader;
    private final TerminalScreen terminalScreen;

    // --- CONSTRUCTORS ---
    /**
     * Creates a reader that takes its keys from the key reader and shows its
     * pages on the terminal screen.
     */
    public MenuReader(KeyReader keyReader, TerminalScreen terminalScreen) {
        this.keyReader = keyReader;
        this.terminalScreen = terminalScreen;
    }

    // --- FUNCS ---
    /**
     * Shows the page and waits until the player confirms a line, and gives its
     * index, or cancels, and gives an empty answer.
     *
     * @param itemCount          how many lines the list has, at least 1
     * @param buildPageForCursor builds the page to show when the cursor is on an index
     * @throws FightAbandonedException if the player presses Q or the keyboard ends
     */
    public OptionalInt chooseIndex(int itemCount, IntFunction<String> buildPageForCursor) {
        int cursor = 0;
        showPage(buildPageForCursor.apply(cursor));
        while (true) {
            PlayerKey key = this.keyReader.readNextKey();
            if (key == PlayerKey.CONFIRM) {
                return OptionalInt.of(cursor);
            }
            if (key == PlayerKey.CANCEL) {
                return OptionalInt.empty();
            }
            leaveIfQuit(key);
            int movedCursor = moveCursor(cursor, key, itemCount);
            if (movedCursor != cursor) {
                cursor = movedCursor;
                showPage(buildPageForCursor.apply(cursor));
            }
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Ends the fight when the key is Q, which is also what the end of the keyboard gives.
     */
    private void leaveIfQuit(PlayerKey key) {
        if (key == PlayerKey.QUIT) {
            throw new FightAbandonedException();
        }
    }

    /**
     * Returns where the cursor goes after the key, wrapping around at the ends.
     * Any key that is not a direction leaves the cursor where it is.
     */
    private int moveCursor(int cursor, PlayerKey key, int itemCount) {
        if (KEYS_THAT_MOVE_UP.contains(key)) {
            return (cursor + itemCount - 1) % itemCount;
        }
        if (KEYS_THAT_MOVE_DOWN.contains(key)) {
            return (cursor + 1) % itemCount;
        }
        return cursor;
    }

    /**
     * Wipes the terminal, so no line of the last page stays, and shows the page.
     */
    private void showPage(String pageText) {
        this.terminalScreen.wipe();
        this.terminalScreen.showFromTop(pageText);
    }
}
