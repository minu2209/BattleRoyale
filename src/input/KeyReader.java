package input;

// --- LIBS ---
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;

/**
 * Reads one key at a time from an input stream and says what it means to the
 * game: W A S D, H J K L (vim) and the arrow keys move, Q quits. Letters can be
 * upper or lower case. An arrow key arrives as three codes (escape, a bracket
 * and a letter), and this class joins them into one key. When the stream ends
 * it answers QUIT, so a closed input can never leave the game looping.
 */
public class KeyReader {
    // --- GLOBAL VARS ---
    private static final int ESCAPE_CODE = 27;
    private static final int END_OF_STREAM_CODE = -1;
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
    private final InputStream inputStream;

    // --- CONSTRUCTORS ---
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
        int lowerCaseCode = Character.toLowerCase(code);
        return LOWER_CASE_LETTER_KEYS.getOrDefault(lowerCaseCode, PlayerKey.OTHER);
    }

    // --- HELPER FUNCS ---
    /**
     * Reads the rest of an arrow key after its escape code. A lone escape key
     * has nothing after it, so it must not wait for more.
     */
    private PlayerKey readArrowKeyAfterEscape() {
        if (!hasCodeWaiting()) {
            return PlayerKey.OTHER;
        }
        int prefixCode = readNextCode();

        if (!ARROW_PREFIX_CODES.contains(prefixCode)) {
            return PlayerKey.OTHER;
        }
        int lastCode = readNextCode();
        return ARROW_LAST_CODES.getOrDefault(lastCode, PlayerKey.OTHER);
    }

    private boolean hasCodeWaiting() {
        try {
            return this.inputStream.available() > 0;
        } catch (IOException unreadableStream) {
            return false;
        }
    }

    private int readNextCode() {
        try {
            return this.inputStream.read();
        } catch (IOException unreadableStream) {
            return END_OF_STREAM_CODE;
        }
    }
}
