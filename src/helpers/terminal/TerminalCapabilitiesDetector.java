package helpers.terminal;

// --- LIBS ---
import java.util.Locale;
import java.io.IOException;
import helpers.os.OperatingSystem;
import helpers.enums.ColorMode;

public final class TerminalCapabilitiesDetector {
    // --- CONSTRUCTORS ---
    private TerminalCapabilitiesDetector() {
    }

    // --- FUNCS ---
    /**
     * @throws IllegalStateException when the capabilities were already detected
     */
    public static synchronized void detectCapabilities() {
        boolean isEscapeSequenceSupported;
        ColorMode colorMode;

        if (OperatingSystem.isWindows()) {
            isEscapeSequenceSupported = tryEnableVirtualTerminal();
            colorMode = ColorMode.TRUE_COLOR;
        } else {
            isEscapeSequenceSupported = (isTerminalVariableUsable()
                    && UnixConsoleMode.isTerminal(UnixConsoleMode.LibcDefs.STDOUT_FILENO));
            colorMode = detectUnixColorMode();
        }

        TerminalCapabilities.setEscapeSequencesSupported(isEscapeSequenceSupported);
        if (!isEscapeSequenceSupported) {
            return;
        }
        TerminalCapabilities.setColorMode(colorMode);
    }

    // --- HELPER FUNCS ---
    private static boolean tryEnableVirtualTerminal() {
        try {
            WindowsConsoleMode.enableVirtualTerminalProcessing();
        } catch (IOException e) {
            // Failure means the console doesn't support escape sequences
            return false;
        }
        return true;
    }

    private static boolean isTerminalVariableUsable() {
        String terminalType = System.getenv("TERM");

        if (terminalType == null || terminalType.equals("dumb")) {
            return false;
        }
        return true;
    }

    private static ColorMode detectUnixColorMode() {
        if (isTrueColorTerm()) {
            return ColorMode.TRUE_COLOR;
        } else if (is256Color()) {
            return ColorMode.COLORS_256;
        }

        return ColorMode.COLORS_16;
    }

    private static boolean is256Color() {
        if (!isTerminalVariableUsable()) {
            return false;
        }
        String terminalType = System.getenv("TERM");

        return (terminalType.contains("256color"));
    }

    private static boolean isTrueColorTerm() {
        String colorTermValue = System.getenv("COLORTERM");

        if (colorTermValue == null) {
            return false;
        }

        colorTermValue = colorTermValue.toLowerCase(Locale.ROOT);
        return (colorTermValue.contains("truecolor") || colorTermValue.contains("24bit"));
    }
}
