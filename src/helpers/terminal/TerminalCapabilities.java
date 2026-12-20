package helpers.terminal;

// --- LIBS ---
import helpers.enums.ColorMode;

/** The capabilities values are set once at startup by the detector */
public final class TerminalCapabilities {
    // --- GLOBAL VARS ---
    private static ColorMode colorMode;
    private static Boolean supportsEscapeSequences;

    // --- CONSTRUCTORS ---
    private TerminalCapabilities() {
    }

    // --- GETTERS & SETTERS ---
    /** Returns the ANSI default, 16 colours, when unset */
    public static ColorMode getColorMode() {
        if (colorMode == null) {
            return ColorMode.COLORS_16;
        }

        return colorMode;
    }

    /** It returns false when the value hasn't been set yet */
    public static boolean isEscapeSequencesSupported() {
        if (supportsEscapeSequences == null) {
            return false;
        }

        return supportsEscapeSequences;
    }

    /** @throws IllegalStateException when colorMode is already set */
    static void setColorMode(ColorMode detectedColorMode) {
        if (colorMode != null) {
            throw new IllegalStateException(
                    "Color mode has already been set to: " + getColorMode() + " and cannot be set again.");
        }
        colorMode = detectedColorMode;
    }

    /** @throws IllegalStateException when supportsEscapeSequences is already set */
    static void setEscapeSequencesSupported(boolean detectedEscapeSequencesSupport) {
        if (supportsEscapeSequences != null) {
            throw new IllegalStateException("Escape sequence support was already set to: "
                    + isEscapeSequencesSupported() + " and cannot be set again.");
        }
        supportsEscapeSequences = detectedEscapeSequencesSupport;
    }
}
