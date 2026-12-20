import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/** Runs an action and gives back everything it printed to the console. */
class OutputCapture {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private OutputCapture() {
    }

    // --- FUNCS ---
    /**
     * Runs the action with the console redirected, puts the console back, and
     * returns what was printed.
     */
    static String captureOutputOf(Runnable action) {
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream capturedBytes = new ByteArrayOutputStream();

        System.setOut(new PrintStream(capturedBytes));
        try {
            action.run();
        } finally {
            System.out.flush();
            System.setOut(originalOutput);
        }
        return capturedBytes.toString();
    }
}
