package weapons;

// --- LIBS ---
import java.nio.file.Path;
import helpers.logging.ProblemLog;

/**
 * Says what went wrong with a weapon, in the words of the weapons, and leaves
 * the writing to ProblemLog. It has two kinds of entry: REJECTED, a value that
 * could not be used, and REFUSED, an action asked when it is not allowed. It has
 * no instances: every function is static.
 */
public final class WeaponProblemLog {
    // --- GLOBAL VARS ---
    public static final Path LOG_FILE_PATH = Path.of("logs", "weapons", "problems.log");
    private static final String REJECTED_TAG = "REJECTED";
    private static final String REFUSED_TAG = "REFUSED";

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private WeaponProblemLog() {
    }

    // --- FUNCS ---
    /**
     * Writes that a value was rejected and gives back the exception to throw, so
     * the caller can log and throw in one line: throw logRejectedArgument(...).
     */
    public static IllegalArgumentException logRejectedArgument(Class<?> rejectingClass, String rejectionReason) {
        ProblemLog.logOnce(LOG_FILE_PATH, REJECTED_TAG, rejectionReason, rejectingClass);

        return new IllegalArgumentException(rejectionReason);
    }

    /**
     * Writes that an action was refused and gives back the exception to throw.
     */
    public static IllegalStateException logRefusedAction(Class<?> refusingClass, String refusalReason) {
        ProblemLog.logOnce(LOG_FILE_PATH, REFUSED_TAG, refusalReason, refusingClass);

        return new IllegalStateException(refusalReason);
    }
}
