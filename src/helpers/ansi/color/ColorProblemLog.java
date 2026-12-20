package helpers.ansi.color;

// --- LIBS ---
import helpers.logging.ProblemLog;
import java.nio.file.Path;

/**
 * Says what went wrong with a colour, in the words of colours, and leaves the
 * writing to ProblemLog. There are two kinds of entry: CLAMPED, a colour that had
 * to be changed to fit the range 0 to 255 and still works, and REJECTED, a colour
 * that could not be used at all. It has no instances: every function is static.
 */
public final class ColorProblemLog {
    // --- GLOBAL VARS ---
    public static final Path LOG_FILE_PATH = Path.of("logs", "color", "problems.log");
    private static final String CLAMPED_TAG = "CLAMPED";
    private static final String REJECTED_TAG = "REJECTED";

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private ColorProblemLog() {
    }

    // --- FUNCS ---
    /**
     * Writes that three channels were outside 0 to 255 and were clamped. The entry
     * shows what was asked for, the colour that was used instead and its hex code,
     * which many editors draw as a colour square.
     */
    public static void logClampedColor(Class<? extends Color> colorClass, RequestedRgb requestedChannels,
            RgbChannels clampedChannels) {
        String requestedText = requestedChannels.convertToRgbText();
        String clampedText = clampedChannels.convertToRgbText();

        String description = requestedText + "  ->  " + clampedText + "  " + clampedChannels.convertToHexCode();

        ProblemLog.logOnce(LOG_FILE_PATH, CLAMPED_TAG, description, colorClass);
    }

    /**
     * Writes that a hex code could not be turned into a colour, with the reason
     * the parser gave.
     */
    public static void logRejectedHexColor(Class<? extends Color> colorClass, String hexCode, String rejectionReason) {
        String description = "hex \"" + hexCode + "\"  ->  " + rejectionReason;

        ProblemLog.logOnce(LOG_FILE_PATH, REJECTED_TAG, description, colorClass);
    }
}
