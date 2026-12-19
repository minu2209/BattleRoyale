package input;

// --- LIBS ---
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;

/**
 * Reads one key at a time from an input stream and says what it means to the
 * game: W A S D, H J K L (vim) and the arrow keys move, Q quits. In the menus E
 * and the space bar confirm, B, backspace and a lone escape cancel, and Enter
 * confirms too when the terminal is in raw mode (see setLineBreakConfirms).
 * Letters can be upper or lower case. An arrow key arrives as three codes (escape, a bracket
 * and a letter), and this class joins them into one key. When the stream ends
 * it answers QUIT, so a closed input can never leave the game looping.
 */
public class KeyReader {
    // --- GLOBAL VARS ---
    private static final int ESCAPE_CODE = 27;
    private static final int END_OF_STREAM_CODE = -1;
    private static final Set<Integer> LINE_BREAK_CODES = Set.of(10, 13);
    private static final Set<Integer> ARROW_PREFIX_CODES = Set.of((int) '[', (int) 'O');
    private static final Map<Integer, PlayerKey> ARROW_LAST_CODES = Map.of(
            (int) 'A', PlayerKey.UP,
            (int) 'B', PlayerKey.DOWN,
            (int) 'C', PlayerKey.RIGHT,
            (int) 'D', PlayerKey.LEFT);
    private static final Map<Integer, PlayerKey> LOWER_CASE_LETTER_KEYS = Map.of(
            (int) 'w', PlayerKey.UP,
            (int) 'k', PlayerKey.UP,
            (int) 's', PlayerKey.DOWN,
            (int) 'j', PlayerKey.DOWN,
            (int) 'a', PlayerKey.LEFT,
            (int) 'h', PlayerKey.LEFT,
            (int) 'd', PlayerKey.RIGHT,
            (int) 'l', PlayerKey.RIGHT,
            (int) 'q', PlayerKey.QUIT);
    private static final Map<Integer, PlayerKey> MENU_KEYS = Map.of(
            (int) 'e', PlayerKey.CONFIRM,
            (int) ' ', PlayerKey.CONFIRM,
            (int) 'b', PlayerKey.CANCEL,
            127, PlayerKey.CANCEL,
            8, PlayerKey.CANCEL);
    private final InputStream inputStream;
    private boolean lineBreakConfirms = false;

    // --- CONSTRUCTORS ---
    /**
     * Creates a reader of the given stream, where Enter does not confirm yet.
     */
    public KeyReader(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    // --- FUNCS ---
    /**
     * Waits for the next key and returns what it means. It blocks until a key
     * arrives.
     */
    public PlayerKey readNextKey() {
        int code = readNextCode();

        if (code == END_OF_STREAM_CODE) {
            return PlayerKey.QUIT;
        }
        if (code == ESCAPE_CODE) {
            return readArrowKeyAfterEscape();
        }
        if (LINE_BREAK_CODES.contains(code)) {
            return findKeyOfLineBreak();
        }
        int lowerCaseCode = Character.toLowerCase(code);
        PlayerKey menuKey = MENU_KEYS.getOrDefault(lowerCaseCode, PlayerKey.OTHER);
        return LOWER_CASE_LETTER_KEYS.getOrDefault(lowerCaseCode, menuKey);
    }

    // --- GETTERS & SETTERS ---
    /**
     * Says whether Enter confirms. It must be on only in raw mode: otherwise
     * every key is followed by the Enter that sends it, and that Enter would
     * confirm by itself.
     */
    public void setLineBreakConfirms(boolean lineBreakConfirms) {
        this.lineBreakConfirms = lineBreakConfirms;
    }

    // --- HELPER FUNCS ---
    /**
     * Reads the rest of an arrow key after its escape code. A lone escape key
     * has nothing after it, so it must not wait for more, and it cancels.
     */
    private PlayerKey readArrowKeyAfterEscape() {
        if (!hasCodeWaiting()) {
            return PlayerKey.CANCEL;
        }
        int prefixCode = readNextCode();

        if (!ARROW_PREFIX_CODES.contains(prefixCode)) {
            return PlayerKey.OTHER;
        }
        int lastCode = readNextCode();
        return ARROW_LAST_CODES.getOrDefault(lastCode, PlayerKey.OTHER);
    }

    /**
     * Enter confirms in raw mode, and in the other mode it is only the end of the line.
     */
    private PlayerKey findKeyOfLineBreak() {
        if (this.lineBreakConfirms) {
            return PlayerKey.CONFIRM;
        }
        return PlayerKey.OTHER;
    }

    /**
     * Says whether a code is waiting to be read, without blocking.
     */
    private boolean hasCodeWaiting() {
        try {
            return this.inputStream.available() > 0;
        } catch (IOException unreadableStream) {
            return false;
        }
    }

    /**
     * Reads one code, or the end-of-stream code if the stream cannot be read.
     */
    private int readNextCode() {
        try {
            return this.inputStream.read();
        } catch (IOException unreadableStream) {
            return END_OF_STREAM_CODE;
        }
    }
}
