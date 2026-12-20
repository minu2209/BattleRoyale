package input;

// --- LIBS ---
import helpers.terminal.RawConsoleInput;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

/**
 * The keyboard of a real terminal, read one key at a time with no Enter and no
 * echo, in Windows and in Linux and macOS. It reads through RawConsoleInput (which
 * needs the JNA library) and hands the keys to the KeyReader in one single way:
 * the arrow keys of Windows, which arrive as one special code, are turned into the
 * three codes (escape, bracket, letter) that a Linux terminal sends. Ctrl+C is
 * turned into Q, because while the game reads keys the system does not stop the
 * program on Ctrl+C. Close it when the game is done, so the terminal gets its
 * normal mode back.
 */
public class ConsoleInputStream extends InputStream {
    // --- GLOBAL VARS ---
    private static final int NO_KEY_WAITING_CODE = -2;
    private static final int CONTROL_C_CODE = 3;
    private static final int ESCAPE_CODE = 27;
    private static final int ARROW_PREFIX_CODE = '[';
    private static final int QUIT_CODE = 'q';
    // The Windows codes of the arrow keys (0xE000 plus the scan code) and the last letter of their escape sequence
    private static final Map<Integer, Integer> ARROW_LETTER_OF_WINDOWS_CODE = Map.of(
            0xE048, (int) 'A',
            0xE050, (int) 'B',
            0xE04D, (int) 'C',
            0xE04B, (int) 'D');
    private final Deque<Integer> waitingCodes = new ArrayDeque<>();

    // --- FUNCS ---
    /**
     * Waits for the next code and returns it. The end of the input is -1.
     */
    @Override
    public int read() throws IOException {
        if (this.waitingCodes.isEmpty()) {
            queueCodesOf(RawConsoleInput.read(true));
        }
        return this.waitingCodes.removeFirst();
    }

    /**
     * Returns how many codes can be read right now without waiting. It looks at
     * the keyboard, so a lone escape key can be told from the start of an arrow.
     */
    @Override
    public int available() throws IOException {
        if (this.waitingCodes.isEmpty()) {
            int rawCode = RawConsoleInput.read(false);

            if (rawCode != NO_KEY_WAITING_CODE) {
                queueCodesOf(rawCode);
            }
        }
        return this.waitingCodes.size();
    }

    /**
     * Gives the terminal its normal mode back (echo on, Ctrl+C working).
     */
    @Override
    public void close() throws IOException {
        RawConsoleInput.resetConsoleMode();
    }

    // --- HELPER FUNCS ---
    /**
     * Puts the codes that one raw code stands for in the line of codes to read.
     */
    private void queueCodesOf(int rawCode) {
        Integer arrowLetter = ARROW_LETTER_OF_WINDOWS_CODE.get(rawCode);

        if (arrowLetter != null) {
            this.waitingCodes.addLast(ESCAPE_CODE);
            this.waitingCodes.addLast(ARROW_PREFIX_CODE);
            this.waitingCodes.addLast(arrowLetter);
            return;
        }
        if (rawCode == CONTROL_C_CODE) {
            this.waitingCodes.addLast(QUIT_CODE);
            return;
        }
        this.waitingCodes.addLast(rawCode);
    }
}
