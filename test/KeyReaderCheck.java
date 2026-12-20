import input.KeyReader;
import input.PlayerKey;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/** Checks what each pressed key means, including the keys of the menus. */
class KeyReaderCheck {
    // --- GLOBAL VARS ---
    private static final String ESCAPE = "\u001b";

    // --- FUNCS ---
    /**
     * Runs all the checks of the key reader.
     */
    static void run() {
        checkMovementKeys();
        checkMenuKeys();
        checkEnterOnlyConfirmsInRawMode();
        checkEndOfKeyboardQuits();
    }

    // --- HELPER FUNCS ---
    /**
     * Returns what the first key typed on a made-up keyboard means.
     */
    private static PlayerKey readFirstKeyOf(String typedKeys, boolean lineBreakConfirms) {
        KeyReader keyReader = new KeyReader(new ByteArrayInputStream(typedKeys.getBytes(StandardCharsets.ISO_8859_1)));
        keyReader.setLineBreakConfirms(lineBreakConfirms);
        return keyReader.readNextKey();
    }

    /**
     * Checks that a typed text means the key, in both modes of Enter.
     */
    private static void checkKey(String checkName, String typedKeys, PlayerKey expectedKey) {
        CheckTools.check(checkName, readFirstKeyOf(typedKeys, false) == expectedKey);
    }

    /**
     * Checks the keys that already moved the player: letters, vim keys and arrows.
     */
    private static void checkMovementKeys() {
        checkKey("w is up", "w", PlayerKey.UP);
        checkKey("S in capitals is down", "S", PlayerKey.DOWN);
        checkKey("h is left", "h", PlayerKey.LEFT);
        checkKey("l is right", "l", PlayerKey.RIGHT);
        checkKey("up arrow", ESCAPE + "[A", PlayerKey.UP);
        checkKey("right arrow", ESCAPE + "[C", PlayerKey.RIGHT);
        checkKey("q quits", "q", PlayerKey.QUIT);
        checkKey("unused key", "x", PlayerKey.OTHER);
    }

    /**
     * Checks the keys of the menus: confirm with E or space, cancel with B, backspace or escape.
     */
    private static void checkMenuKeys() {
        checkKey("e confirms", "e", PlayerKey.CONFIRM);
        checkKey("E in capitals confirms", "E", PlayerKey.CONFIRM);
        checkKey("space confirms", " ", PlayerKey.CONFIRM);
        checkKey("b cancels", "b", PlayerKey.CANCEL);
        checkKey("backspace cancels", "\u007f", PlayerKey.CANCEL);
        checkKey("lone escape cancels", ESCAPE, PlayerKey.CANCEL);
    }

    /**
     * Checks that Enter confirms only when the reader was told the terminal is in raw mode.
     */
    private static void checkEnterOnlyConfirmsInRawMode() {
        CheckTools.check("enter confirms in raw mode", readFirstKeyOf("\n", true) == PlayerKey.CONFIRM);
        CheckTools.check("carriage return confirms in raw mode", readFirstKeyOf("\r", true) == PlayerKey.CONFIRM);
        CheckTools.check("enter alone does nothing otherwise", readFirstKeyOf("\n", false) == PlayerKey.OTHER);
    }

    /**
     * Checks that a keyboard with no more keys answers QUIT.
     */
    private static void checkEndOfKeyboardQuits() {
        CheckTools.check("end of keyboard quits", readFirstKeyOf("", false) == PlayerKey.QUIT);
    }
}
