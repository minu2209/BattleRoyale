package helpers.logging;

// --- LIBS ---
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import helpers.files.LogFileAppender;

/**
 * Writes problems found while the game runs to a log file, so they can be found
 * and fixed quickly. Each area of the game (colours, enemies...) writes to its
 * own file and only has to say what happened. Every entry has the time, a tag,
 * the description, the kind of object and the code that created it. The same
 * problem from the same place is written only once per run and file. It has no
 * instances: every function is static.
 */
public final class ProblemLog {
    // --- GLOBAL VARS ---
    private static final DateTimeFormatter RUN_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter ENTRY_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final Set<String> reportedProblems = new HashSet<>();
    private static final Set<Path> logFilesWithRunHeader = new HashSet<>();
    private static final Set<Path> logFilesWithReportedFailure = new HashSet<>();

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private ProblemLog() {
    }

    // --- FUNCS ---
    /**
     * Writes one entry at the end of the given file, unless the same problem from
     * the same place was already written in this run. Without this, one bad value
     * used in a loop would write the same line thousands of times. A log must never
     * stop the game, so a write error is only reported once on the error output.
     */
    public static void logOnce(Path logFilePath, String tag, String description, Class<?> classWithProblem) {
        String objectName = classWithProblem.getSimpleName();
        String objectCreator = CodeOriginFinder.findCreatorOf(classWithProblem);

        String problemDescription = String.format(Locale.ROOT, "%-8s  %s  %s  at %s",
                tag, description, objectName, objectCreator);

        boolean isNewProblem = reportedProblems.add(logFilePath + "  " + problemDescription);
        if (!isNewProblem) {
            return;
        }

        writeRunHeaderOnce(logFilePath);
        String entryTime = LocalDateTime.now().format(ENTRY_TIME_FORMAT);
        writeLine(logFilePath, entryTime + "  " + problemDescription);
    }

    // --- HELPER FUNCS ---
    /**
     * Writes the line that starts this run in the file, the first time something
     * is written to it, so the entries of different runs can be told apart.
     */
    private static void writeRunHeaderOnce(Path logFilePath) {
        boolean isFirstWriteOfRun = logFilesWithRunHeader.add(logFilePath);
        if (!isFirstWriteOfRun) {
            return;
        }

        String runTime = LocalDateTime.now().format(RUN_TIME_FORMAT);
        writeLine(logFilePath, "=== run " + runTime + " ===");
    }

    /**
     * Writes one line to the log file. If it cannot be written, the error is
     * reported and the game goes on.
     */
    private static void writeLine(Path logFilePath, String line) {
        try {
            LogFileAppender.appendLine(logFilePath, line);
        } catch (IOException exception) {
            reportWriteFailureOnce(logFilePath, exception);
        }
    }

    /**
     * Tells on the error output that a log file cannot be written. It does it only
     * the first time for each file, to avoid repeating it for every problem.
     */
    private static void reportWriteFailureOnce(Path logFilePath, IOException exception) {
        boolean isFirstFailure = logFilesWithReportedFailure.add(logFilePath);
        if (!isFirstFailure) {
            return;
        }

        System.err.println("The log " + logFilePath + " cannot be written: " + exception);
    }
}
