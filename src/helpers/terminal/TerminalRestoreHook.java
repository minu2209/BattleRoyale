package helpers.terminal;

// --- LIBS ---
import helpers.ansi.ANSI_Control;
import helpers.ansi.ANSI_Screen;

public final class TerminalRestoreHook {
    // --- GLOBAL VARS ---
    private static boolean isHookRegistered;

    // --- CONSTRUCTORS ---
    private TerminalRestoreHook() {
    }

    // --- FUNCS ---
    /**
     * Registers the hook that restores the original console modes and the screen
     * state at shutdown. Additional calls are ignored.
     */
    public static synchronized void registerShutdownHook() {
        if (isHookRegistered) {
            return;
        }
        Thread restoreThread = new Thread(() -> restoreTerminalOriginalMode());

        Runtime.getRuntime().addShutdownHook(restoreThread);
        isHookRegistered = true;
    }

    // --- HELPER FUNCS ---
    private static void restoreTerminalOriginalMode() {
        restoreScreenState();
        restoreInputMode();
        restoreOutputMode();
    }

    private static void restoreInputMode() {
        try {
            RawConsoleInput.resetConsoleMode();
        } catch (Exception e) {
            notifyOfError("input", e);
        }
    }

    private static void restoreOutputMode() {
        try {
            WindowsConsoleMode.restoreOutputConsoleMode();
        } catch (Exception e) {
            notifyOfError("output", e);
        }
    }

    /**
     * Shows the cursor and leaves the alternate screen, so the player's terminal is
     * left as it was found.
     */
    private static void restoreScreenState() {
        if (!TerminalCapabilities.isEscapeSequencesSupported()) {
            return; // No escape sequences were ever sent, so there is nothing to restore
        }

        System.out.print(ANSI_Control.RESET + ANSI_Screen.SHOW_CURSOR + ANSI_Screen.LEAVE_ALT_SCREEN);
        System.out.flush();
    }

    private static void notifyOfError(String modeName, Exception e) {
        System.err.printf("Failed to restore the %s console mode: %s%n", modeName, e.getMessage());
    }

}
