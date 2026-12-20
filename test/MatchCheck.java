import game.MatchConsole;
import input.ConsoleLineReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Checks the console match of Miguel's part with typed answers: the line reader,
 * a whole match played to its end with the history saved, and a save to a path
 * that cannot be written. The only user has an area attack (Dwarf), so no
 * target is asked and the typed answers are always the same.
 */
class MatchCheck {
    // --- GLOBAL VARS ---
    private static final String SETUP_ANSWERS = "1\n3\neasy\nTester\ndwarf\n";
    private static final String UNWRITABLE_PATH = "/this_folder_does_not_exist_for_the_checks/history.txt";

    // --- FUNCS ---
    /**
     * Runs all the checks of the console match.
     */
    static void run() {
        checkLineReader();
        checkTwoMatchesInARow();
    }

    // --- HELPER FUNCS ---
    /**
     * Makes the keyboard of the program a text that was typed on purpose.
     */
    private static void typeOnKeyboard(String typedText) {
        System.setIn(new ByteArrayInputStream(typedText.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * Checks that a line ends at a line break (with or without the carriage
     * return of Windows), that the next reader finds the rest, and that the end
     * of the keyboard answers null.
     */
    private static void checkLineReader() {
        typeOnKeyboard("first\r\n  second  \nthird");

        CheckTools.check("line with carriage return", "first".equals(ConsoleLineReader.readLine()));
        CheckTools.check("line is trimmed", "second".equals(ConsoleLineReader.readLine()));
        CheckTools.check("last line without break", "third".equals(ConsoleLineReader.readLine()));
        CheckTools.check("end of keyboard is null", ConsoleLineReader.readLine() == null);
    }

    /**
     * Plays a match and saves its history, then plays another one and tries to save
     * it where it cannot be saved. Both go through the same Scanner of the match.
     */
    private static void checkTwoMatchesInARow() {
        Path historyFile = createTemporaryHistoryFile();

        typeOnKeyboard(SETUP_ANSWERS + "yes\n" + historyFile + "\n" + SETUP_ANSWERS + "yes\n" + UNWRITABLE_PATH + "\n");
        String firstOutput = OutputCapture.captureOutputOf(MatchConsole::run);
        String secondOutput = OutputCapture.captureOutputOf(MatchConsole::run);

        boolean hasWinner = firstOutput.contains("WINNER");
        boolean hasDraw = firstOutput.contains("DRAW");

        CheckTools.check("match: it ends with a winner or with a draw, not both", hasWinner != hasDraw);
        CheckTools.check("match: history was saved", firstOutput.contains("Match history saved to"));
        CheckTools.check("match: history file has the match", readFile(historyFile).contains("--- TURN 1 ---"));
        CheckTools.check("match: players are listed", firstOutput.contains("Tester"));
        CheckTools.check("match: unwritable path is reported", secondOutput.contains("[ERROR] Error writing file"));
        CheckTools.check("match: error does not say saved", !secondOutput.contains("Match history saved to"));
        CheckTools.check("match: second match played too", secondOutput.contains("===== Turn 1"));
        deleteQuietly(historyFile);
    }

    /**
     * Creates an empty file for the history, so its path can be typed.
     */
    private static Path createTemporaryHistoryFile() {
        try {
            return Files.createTempFile("battle_royale_history", ".txt");
        } catch (IOException cannotCreate) {
            throw new IllegalStateException("The check could not create a file", cannotCreate);
        }
    }

    /**
     * Returns the text of the file, or an empty text when it cannot be read.
     */
    private static String readFile(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException unreadable) {
            return "";
        }
    }

    /**
     * Deletes the file and ignores the error when it cannot.
     */
    private static void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException undeletable) {
            System.err.println("The check could not delete " + file);
        }
    }
}
