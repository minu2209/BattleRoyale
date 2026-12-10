package helpers.terminal;

// --- LIBS ---
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.Pointer;

public final class WindowsConsoleMode {
    // --- GLOBAL VARS ---
    private static boolean initDone;
    private static final boolean isWindows = System.getProperty("os.name").startsWith("Windows");
    private static Kernel32 kernel32;

    // --- CONSTRUCTS ---
    private WindowsConsoleMode() {
    }

    // --- FUNCS ---
    private static synchronized void initWindows() {
        if (initDone) {
            return;
        }
        kernel32 = Native.load("kernel32", Kernel32.class);
        initDone = true;
    }

    public static interface Kernel32 extends Library {
        int GetConsoleMode(Pointer hConsoleHandle, IntByReference lpMode);

        int SetConsoleMode(Pointer hConsoleHandle, int dwMode);

        Pointer GetStdHandle(int nStdHandle);
    }

    // --- GETTERS & SETTERS ---
    /** NOTE: Returns null on non-Windows systems. **/
    public static Kernel32 getKernel32() {
        if (!isWindows) {
            return null;
        }

        initWindows();
        return kernel32;
    }

    // --- NESTED CLASSES ---
    public static class Kernel32Defs {
        public static final int STD_INPUT_HANDLE = -10;
        public static final int STD_OUTPUT_HANDLE = -11;
        // NOTE: this int shares the same value as ENABLE_ECHO_INPUT
        public static final int ENABLE_VIRTUAL_TERMINAL_PROCESSING = 0x0004;
        public static final int ENABLE_ECHO_INPUT = 0x0004;
        public static final int ENABLE_PROCESSED_INPUT = 0x0001;
        public static final int ENABLE_LINE_INPUT = 0x0002;
        public static final int ENABLE_WINDOW_INPUT = 0x0008;
        public static final long INVALID_HANDLE_VALUE = (Native.POINTER_SIZE == 8) ? -1 : 0xFFFFFFFFL;

    }
}
