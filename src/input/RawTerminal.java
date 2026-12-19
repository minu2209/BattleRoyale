package input;

// --- LIBS ---
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Switches the terminal to raw mode, so a key reaches the game the moment it is
 * pressed, with no Enter and no echo on screen. It uses the stty command, so it
 * works in Linux and macOS terminals. Where stty cannot run (Windows, or the
 * Eclipse console) it reports false and the keys keep needing Enter.
 * <p>
 * The old settings are saved when raw mode starts and put back by restore, which
 * also runs when the program is stopped with Ctrl+C.
 */
public class RawTerminal {
    // --- GLOBAL VARS ---
    private static final String STTY_COMMAND = "stty";
    private String savedSettings; // null while raw mode is off

    // --- FUNCS ---
    /**
     * Turns raw mode on. Returns true if it is on, and false if the terminal
     * could not be switched, in which case nothing changed.
     */
    public boolean tryEnableRawMode() {
        String settingsBeforeRaw = runStty("-g");

        if (settingsBeforeRaw == null) {
            return false;
        }
        String rawModeAnswer = runStty("-icanon", "-echo", "min", "1");

        if (rawModeAnswer == null) {
            return false;
        }
        this.savedSettings = settingsBeforeRaw.trim();
        Runtime.getRuntime().addShutdownHook(new Thread(this::restore));
        return true;
    }

    /**
     * Puts the terminal settings back as they were. It does nothing when raw
     * mode is off, so it is safe to call more than once.
     */
    public void restore() {
        if (this.savedSettings == null) {
            return;
        }
        String settingsToRestore = this.savedSettings;

        this.savedSettings = null;
        runStty(settingsToRestore);
    }

    // --- HELPER FUNCS ---
    /**
     * Runs stty on the terminal this program was started from. Returns what it
     * printed, or null if it could not run or failed.
     */
    private String runStty(String... sttyArguments) {
        List<String> command = new ArrayList<>();

        command.add(STTY_COMMAND);
        command.addAll(List.of(sttyArguments));
        try {
            Process process = new ProcessBuilder(command)
                    .redirectInput(ProcessBuilder.Redirect.INHERIT)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            String printedText = new String(process.getInputStream().readAllBytes());
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                return null;
            }
            return printedText;
        } catch (IOException sttyCannotRun) {
            return null;
        } catch (InterruptedException interruption) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
