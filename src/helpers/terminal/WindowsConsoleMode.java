package helpers.terminal;

// --- LIBS ---
import java.io.IOException;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.Pointer;
import helpers.os.OperatingSystem;

public final class WindowsConsoleMode {
    // --- GLOBAL VARS ---
    private static volatile Kernel32 kernel32;
    private static volatile Integer originalOutputConsoleMode;

    // --- CONSTRUCTORS ---
    private WindowsConsoleMode() {}

    // --- FUNCS ---
    private static synchronized void initKernel32() {
        if (kernel32 != null) {
            return;
        }
        if (!OperatingSystem.isWindows()) {
            throw new IllegalStateException("Windows console initialization attempted on a non-Windows OS");
        }

        kernel32 = Native.load("kernel32", Kernel32.class);
    }

    // TODO: when the renderer exists, move the output-mode enable and restore into
    // its output class (counterpart of an InputReader wrapping RawConsoleInput),
    // keeping WindowsConsoleMode as the low-level handle/mode wrappers only
    /**
     * Resets the output mode to its original values, before the program ran
     *
     * @throws IllegalStateException    when a non-Windows OS tries to initialize a
     *                                  Windows console
     * @throws IOException              when it fails to restore the mode to its
     *                                  original values
     */
    public static void restoreOutputConsoleMode() throws IOException {
        if (originalOutputConsoleMode == null) {
            return;
        }

        int originalOutputConsoleModeCopy = originalOutputConsoleMode;
        Pointer stdOutputConsoleHandle = getStdHandle(Kernel32Defs.STD_OUTPUT_HANDLE);
        setConsoleMode(stdOutputConsoleHandle, originalOutputConsoleModeCopy);
        originalOutputConsoleMode = null;
    }

    /**
     * Turns on escape sequence processing for the console output,
     * does nothing if it was already enabled by this method
     *
     * @throws IllegalStateException    when a non-Windows OS tries to initialize a
     *                                  Windows console
     * @throws IOException              when Windows fails to give the stdout
     *                                  handle, read its mode or set the new mode,
     *                                  for example when output is redirected to
     *                                  a file
     */
    public static void enableVirtualTerminalProcessing() throws IOException {
        if (originalOutputConsoleMode != null) {
            return;
        }

        Pointer stdOutputConsoleHandle = getStdHandle(Kernel32Defs.STD_OUTPUT_HANDLE);
        int currentOutputConsoleMode = getConsoleMode(stdOutputConsoleHandle);
        int modeWithVtEnabled = currentOutputConsoleMode | Kernel32Defs.ENABLE_VIRTUAL_TERMINAL_PROCESSING;
        setConsoleMode(stdOutputConsoleHandle, modeWithVtEnabled);

        // saved only after the set succeeded, so a failed enable leaves nothing to restore
        originalOutputConsoleMode = currentOutputConsoleMode;
    }

    // --- HELPER FUNCS ---
    private static String resolveStdHandleName(int stdHandleId) {
        boolean isValidStdHandleId = (stdHandleId == Kernel32Defs.STD_INPUT_HANDLE)
                || (stdHandleId == Kernel32Defs.STD_OUTPUT_HANDLE);
        String stdInputHandle = "std input handle";
        String stdOutputHandle = "std output handle";

        if (!isValidStdHandleId) {
            throw new IllegalArgumentException("Invalid std handle: " + stdHandleId);
        }

        boolean isInputHandle = (stdHandleId == Kernel32Defs.STD_INPUT_HANDLE);
        return isInputHandle ? stdInputHandle : stdOutputHandle;
    }

    // --- GETTERS & SETTERS ---
    /**
     * @throws IllegalArgumentException when it receives an invalid or unrecognized
     *                                  handle
     * @throws IllegalStateException    when a non-Windows OS tries to initialize a
     *                                  Windows console
     * @throws IOException              when Windows returns no usable handle (null
     *                                  or invalid), for example when the process
     *                                  has no console attached
     */
    public static Pointer getStdHandle(int stdHandleId) throws IOException {
        String handleName = resolveStdHandleName(stdHandleId);

        Pointer handle = getKernel32().GetStdHandle(stdHandleId);
        long handleValue = Pointer.nativeValue(handle);
        boolean isInvalidHandle = (handleValue == 0 || handleValue == Kernel32Defs.INVALID_HANDLE_VALUE);
        if (isInvalidHandle) {
            throw new IOException("GetStdHandle(" + handleName + ":" + stdHandleId + ") failed.");
        }
        return handle;
    }

    /**
     * @throws IllegalStateException when a non-Windows OS tries to initialize a
     *                               Windows console
     * @throws IOException           when Windows cannot read the mode of the
     *                               handle, for example when it is not a console
     *                               handle or output is redirected to a file
     */
    public static int getConsoleMode(Pointer handle) throws IOException {
        IntByReference mode = new IntByReference();
        boolean callSucceeded = (getKernel32().GetConsoleMode(handle, mode) != 0);
        if (!callSucceeded) {
            throw new IOException("GetConsoleMode() failed for handle: " + Pointer.nativeValue(handle) + ".");
        }
        return mode.getValue();
    }

    /**
     * @throws IllegalStateException when a non-Windows OS tries to initialize a
     *                               Windows console
     * @throws IOException           when Windows rejects the new mode for the
     *                               handle, for example when it does not support
     *                               the requested flag
     */
    public static void setConsoleMode(Pointer handle, int mode) throws IOException {
        boolean callSucceeded = (getKernel32().SetConsoleMode(handle, mode) != 0);
        if (!callSucceeded) {
            throw new IOException("SetConsoleMode() failed for handle: " + Pointer.nativeValue(handle) + ".");
        }
    }

    private static Kernel32 getKernel32() {
        if (kernel32 == null) {
            initKernel32();
        }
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

    public static interface Kernel32 extends Library {
        int GetConsoleMode(Pointer hConsoleHandle, IntByReference lpMode);

        int SetConsoleMode(Pointer hConsoleHandle, int dwMode);

        Pointer GetStdHandle(int nStdHandle);
    }
}
