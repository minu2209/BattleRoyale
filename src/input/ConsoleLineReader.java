package input;

// --- LIBS ---
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;

/**
 * Reads one typed line from the keyboard, for the menus of the game. It reads
 * byte by byte and keeps nothing for later, so the next reader of the keyboard
 * (the Scanner of the console match, or the key reader of the dungeon) finds
 * every key that was not part of this line. It has no instances: every function
 * is static.
 */
public final class ConsoleLineReader {
    // --- GLOBAL VARS ---
    private static final int END_OF_STREAM_CODE = -1;
    private static final int NEW_LINE_CODE = '\n';
    private static final int CARRIAGE_RETURN_CODE = '\r';

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private ConsoleLineReader() {
    }

    // --- FUNCS ---
    /**
     * Waits for a line and returns it without its line break, trimmed. Returns
     * null when the keyboard has ended.
     */
    public static String readLine() {
        ByteArrayOutputStream typedBytes = new ByteArrayOutputStream();
        boolean hasKeyboardEnded;

        try {
            hasKeyboardEnded = readBytesUntilLineBreak(typedBytes);
        } catch (IOException unreadableKeyboard) {
            return null;
        }
        return findLineText(typedBytes, hasKeyboardEnded);
    }

    // --- HELPER FUNCS ---
    /**
     * Reads bytes into the line until the line break. Returns true if the keyboard
     * ended before the line break came.
     */
    private static boolean readBytesUntilLineBreak(ByteArrayOutputStream typedBytes) throws IOException {
        int code = System.in.read();

        while (code != NEW_LINE_CODE) {
            if (code == END_OF_STREAM_CODE) {
                return true;
            }
            keepIfNotCarriageReturn(typedBytes, code);
            code = System.in.read();
        }
        return false;
    }

    /**
     * Returns the typed text, trimmed. When the keyboard ended with nothing typed
     * there is no line, so the answer is null.
     */
    private static String findLineText(ByteArrayOutputStream typedBytes, boolean hasKeyboardEnded) {
        if (hasKeyboardEnded) {
            if (typedBytes.size() == 0) {
                return null;
            }
        }
        return typedBytes.toString(Charset.defaultCharset()).trim();
    }

    /**
     * Windows ends a line with a carriage return and a new line, only the second
     * one ends the line here, so the first one is dropped.
     */
    private static void keepIfNotCarriageReturn(ByteArrayOutputStream typedBytes, int code) {
        if (code != CARRIAGE_RETURN_CODE) {
            typedBytes.write(code);
        }
    }
}
