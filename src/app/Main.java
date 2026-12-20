package app;

// --- LIBS ---
import dungeon.DungeonGame;
import game.MatchConsole;
import helpers.terminal.TerminalCapabilities;
import helpers.terminal.TerminalCapabilitiesDetector;
import helpers.terminal.TerminalRestoreHook;
import input.ConsoleLineReader;
import java.util.List;

/**
 * The only main of the game. It shows the menu of game modes and starts the one
 * the player picks. A mode can also be given as an argument (match or dungeon) to
 * skip the menu, and the argument plain forces plain text with no ANSI codes.
 * <p>
 * Each mode lives in its own package: game (the console match of Miguel's part)
 * and dungeon (the map and the fights). This class only decides which one runs.
 */
public final class Main {
    // --- GLOBAL VARS ---
    private static final String MATCH_WORD = "match";
    private static final String DUNGEON_WORD = "dungeon";
    private static final String PLAIN_WORD = "plain";
    private static final String QUIT_WORD = "q";
    private static final String MENU_TEXT = """

            ================ BATTLE ROYALE ================
              1) Match      players and bots fight in the console, the history can be saved
              2) Dungeon    walk a generated map and fight the enemy groups on it
              Q) Quit
            """;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private Main() {
    }

    // --- FUNCS ---
    /**
     * Starts the game: the mode given as an argument, or the menu.
     */
    public static void main(String[] arguments) {
        List<String> argumentWords = List.of(arguments);
        boolean useAnsiCodes = detectIfAnsiCodesCanBeUsed(argumentWords);

        if (argumentWords.contains(MATCH_WORD)) {
            MatchConsole.run();
            return;
        }
        if (argumentWords.contains(DUNGEON_WORD)) {
            DungeonGame.play(useAnsiCodes);
            return;
        }
        runMenuUntilQuit(useAnsiCodes);
    }

    // --- HELPER FUNCS ---
    /**
     * Shows the menu again and again, until the player quits or the keyboard ends.
     */
    private static void runMenuUntilQuit(boolean useAnsiCodes) {
        boolean isStillRunning = true;

        while (isStillRunning) {
            System.out.print(MENU_TEXT + "Choose: ");
            String choice = ConsoleLineReader.readLine();

            isStillRunning = runChoice(choice, useAnsiCodes);
        }
    }

    /**
     * Runs the mode of the choice. Returns false when the player quit or the
     * keyboard ended, and true when the menu must be shown again.
     */
    private static boolean runChoice(String choice, boolean useAnsiCodes) {
        boolean hasKeyboardEnded = choice == null;

        if (hasKeyboardEnded) {
            return false;
        }
        boolean wantsToQuit = choice.equalsIgnoreCase(QUIT_WORD);

        if (wantsToQuit) {
            return false;
        }
        if (choice.equals("1")) {
            MatchConsole.run();
        } else if (choice.equals("2")) {
            DungeonGame.play(useAnsiCodes);
        } else {
            System.out.println("Choose 1, 2 or Q.");
        }
        return true;
    }

    /**
     * Finds out once if the terminal understands ANSI codes (colours and cursor
     * moves). When it does not, or the player asked for plain text, or the JNA
     * library is missing, the dungeon is drawn as plain text.
     */
    private static boolean detectIfAnsiCodesCanBeUsed(List<String> argumentWords) {
        if (argumentWords.contains(PLAIN_WORD)) {
            return false;
        }
        try {
            TerminalCapabilitiesDetector.detectCapabilities();
        } catch (LinkageError missingLibrary) {
            System.out.println("The JNA library (lib/jna-5.19.1.jar) is not on the classpath, so the game uses plain text.");
            return false;
        }
        TerminalRestoreHook.registerShutdownHook();
        return TerminalCapabilities.isEscapeSequencesSupported();
    }
}
