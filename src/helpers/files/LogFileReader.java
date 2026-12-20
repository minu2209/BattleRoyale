package helpers.files;

// --- LIBS ---
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Reads back the lines of a log file written with LogFileAppender. It has no
 * state and is never created: every function is static.
 */
public final class LogFileReader {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private LogFileReader() {
    }

    // --- FUNCS ---
    /**
     * Returns every line of the file, from the oldest to the newest.
     *
     * @throws IOException if the file does not exist or cannot be read
     */
    public static List<String> readAllLines(Path filePath) throws IOException {
        return Files.readAllLines(filePath, StandardCharsets.UTF_8);
    }

    /**
     * Returns the newest lines of the file, up to the given count, still from the
     * oldest to the newest. A file with fewer lines returns all of them.
     *
     * @throws IOException              if the file does not exist or cannot be read
     * @throws IllegalArgumentException if the count is negative
     */
    public static List<String> readLastLines(Path filePath, int lineCount) throws IOException {
        if (lineCount < 0) {
            throw new IllegalArgumentException("The number of lines to read cannot be negative: " + lineCount);
        }

        List<String> allLines = readAllLines(filePath);

        int firstLineIndex = Math.max(0, allLines.size() - lineCount);
        return allLines.subList(firstLineIndex, allLines.size());
    }
}
