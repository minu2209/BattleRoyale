package helpers.files;

// --- LIBS ---
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Adds lines of text to the end of a log file. It knows nothing about what the
 * lines mean, so any log of the game can use it. It has no state and is never
 * created: every function is static.
 */
public final class LogFileAppender {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private LogFileAppender() {
    }

    // --- FUNCS ---
    /**
     * Adds one line at the end of the file, creating the file and its folder when
     * they do not exist yet. The file is opened and closed on every call, so the
     * line is already on disk even if the program crashes right after.
     *
     * @throws IOException if the folder or the file cannot be created or written
     */
    public static void appendLine(Path filePath, String line) throws IOException {
        Path folderPath = filePath.getParent();
        if (folderPath != null) {
            Files.createDirectories(folderPath);
        }

        Files.writeString(filePath, line + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
