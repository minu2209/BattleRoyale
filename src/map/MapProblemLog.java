package map;

// --- LIBS ---
import java.nio.file.Path;
import helpers.logging.ProblemLog;

/**
 * Says what went wrong while the map is built, in the words of the map, and
 * leaves the writing to ProblemLog. It has one kind of entry: REJECTED, a value
 * that could not be used, so the object was not created or not changed. It has
 * no instances: every function is static.
 */
public final class MapProblemLog {
    // --- GLOBAL VARS ---
    public static final Path LOG_FILE_PATH = Path.of("logs", "map", "problems.log");
    private static final String REJECTED_TAG = "REJECTED";

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private MapProblemLog() {
    }

    // --- FUNCS ---
    /**
     * Writes that a value was rejected and gives back the exception to throw, so
     * the caller can log and throw in one line: throw logRejectedArgument(...).
     * The entry names the class that rejected the value and the code that created
     * it.
     */
    public static IllegalArgumentException logRejectedArgument(Class<?> rejectingClass, String rejectionReason) {
        ProblemLog.logOnce(LOG_FILE_PATH, REJECTED_TAG, rejectionReason, rejectingClass);

        return new IllegalArgumentException(rejectionReason);
    }
}
