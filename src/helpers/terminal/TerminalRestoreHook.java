package helpers.terminal;

public final class TerminalRestoreHook {
    // --- GLOBAL VARS ---
    private static boolean isHookRegistered;

    // --- CONSTRUCTORS ---
    private TerminalRestoreHook() {}

    // --- FUNCS ---
    /**
     * Registers the hook that restores the original console modes at shutdown.
     * Additional calls are ignored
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

    private static void notifyOfError(String modeName, Exception e) {
        System.err.printf("Failed to restore the %s console mode: %s%n", modeName, e.getMessage());
    }
}
