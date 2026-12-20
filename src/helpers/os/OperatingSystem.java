package helpers.os;

public final class OperatingSystem {
    // --- GLOBAL VARS ---
    private static final boolean DETECTED_WINDOWS = System.getProperty("os.name").startsWith("Windows");

    // --- CONSTRUCTORS ---
    private OperatingSystem() {}

    // --- GETTERS & SETTERS ---
    /** Returns false for any Unix OS & true for Windows OS */
    public static boolean isWindows() {
        return DETECTED_WINDOWS;
    }
}
