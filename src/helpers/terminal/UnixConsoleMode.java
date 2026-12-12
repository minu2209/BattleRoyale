package helpers.terminal;

// --- LIBS ---
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import com.sun.jna.LastErrorException;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Structure;


public final class UnixConsoleMode {
    // --- GLOBAL VARS ---
    private static final boolean IS_UNIX = !System.getProperty("os.name").startsWith("Windows"); // TODO: Fix DRY
    private static volatile Libc libc;

    // --- CONSTRUCTORS ---
    private UnixConsoleMode() {}

    // --- FUNCS ---
    private static synchronized void initLibc() {
        if (libc != null) {
            return;
        }
        if (!IS_UNIX) {
            throw new IllegalStateException("Unix console initialization attempted on a Windows OS");
        }
        libc = Native.load("c", Libc.class);
    }
    
    // --- GETTERS & SETTERS ---
    private static Libc getLibc() {
        if (libc == null) {
            initLibc();
        }
        return libc;
    }

    /**
     * It checks if the file descriptor is a terminal
     *
     * @throws IllegalStateException when called in Windows
     */
    public static boolean isTerminal(int fileDescriptor) {
        return getLibc().isatty(fileDescriptor) == 1;
    }

    /**
     * @throws IOException when failing to get terminal attributes
     * @throws IllegalStateException when called in Windows
     */
    public static Termios getTerminalAttrs(int fileDescriptor) throws IOException {
        Termios termios = new Termios();
        String exceptionMessage = "tcgetattr() failed for file descriptor: " + fileDescriptor + ".";

        try {
            boolean callSucceeded = (getLibc().tcgetattr(fileDescriptor, termios) == 0);
            if (!callSucceeded) {
                throw new IOException(exceptionMessage);
            }
        } catch (LastErrorException e) {
            throw new IOException(exceptionMessage, e);
        }
        return termios;
    }

    /**
     * @throws IOException when failing to set terminal attributes
     * @throws IllegalStateException when called in Windows
     */
    public static void setTerminalAttrs(int fileDescriptor, Termios termios) throws IOException {
        String exceptionMessage = "tcsetattr() failed for file descriptor: " + fileDescriptor + ".";

        try {
            boolean callSucceeded = (getLibc().tcsetattr(fileDescriptor, LibcDefs.TCSANOW, termios) == 0);
            if (!callSucceeded) {
                throw new IOException(exceptionMessage);
            }
        } catch (LastErrorException e) {
            throw new IOException(exceptionMessage, e);
        }
    }

    // --- NESTED CLASSES ---
    public static class Termios extends Structure { // termios.h
        public int c_iflag;
        public int c_oflag;
        public int c_cflag;
        public int c_lflag;
        public byte c_line;
        public byte[] filler = new byte[64]; // actual length is platform dependent

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList("c_iflag", "c_oflag", "c_cflag", "c_lflag", "c_line", "filler");
        }

        Termios() {}

        Termios(Termios t) {
            c_iflag = t.c_iflag;
            c_oflag = t.c_oflag;
            c_cflag = t.c_cflag;
            c_lflag = t.c_lflag;
            c_line = t.c_line;
            filler = t.filler.clone();
        }
    }
    
    public static class LibcDefs {
        // termios.h
        public static final int ISIG = 0000001;
        public static final int ICANON = 0000002;
        public static final int ECHO = 0000010;
        public static final int ECHONL = 0000100;
        // NOTE: this int shares the same value as STDIN_FILENO
        public static final int TCSANOW = 0;
        // unistd.h
        public static final int STDIN_FILENO = 0;
        // unistd.h
        public static final int STDOUT_FILENO = 1;
    }

    private static interface Libc extends Library {
        // termios.h
        int tcgetattr(int fd, Termios termios) throws LastErrorException;

        int tcsetattr(int fd, int opt, Termios termios) throws LastErrorException;

        // unistd.h
        int isatty(int fd);
    }
}
