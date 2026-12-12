package helpers.terminal;

/** The capabilities values are set once at startup by the detector */
public final class TerminalCapabilities {
    // --- GLOBAL VARS ---
    private static Boolean trueColor;
    private static Boolean supportsEscapeSequences;

    // --- CONSTRUCTORS ---
    private TerminalCapabilities() {}

    // --- GETTERS & SETTERS ---
    /** it returns false when the value hasn't been set yet */
    public static boolean isTrueColor() {
        if (trueColor == null) {
            return false;
        }

        return trueColor;
    }

    /** it returns false when the value hasn't been set yet */
    public static boolean isEscapeSequencesSupported() {
        if (supportsEscapeSequences == null) {
            return false;
        }

        return supportsEscapeSequences;
    }

    /** @throws IllegalStateException when TrueColor is already set */
    static void setTrueColor(boolean detectedTrueColor) {
        if (trueColor != null) {
            throw new IllegalStateException("True colour support was already set to: " + isTrueColor() + " and cannot be set again.");
        }
        trueColor = detectedTrueColor;
    }

    /** @throws IllegalStateException when supportsEscapeSequences is already set */
    static void setEscapeSequencesSupported(boolean detectedEscapeSequencesSupport) {
        if (supportsEscapeSequences != null) {
            throw new IllegalStateException("Escape sequence support was already set to: " + isEscapeSequencesSupported() + " and cannot be set again.");
        }
        supportsEscapeSequences = detectedEscapeSequencesSupport;
    }
}
