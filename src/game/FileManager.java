package game;

import exceptions.FileWriteException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

// == Clase FileManager ================================================
// Gestiona el guardado del historial de la partida en un fichero.
public final class FileManager {

    // == Constructor ==================================================
    private FileManager() {}

    // == Escritura del historial ======================================
    public static void writeMatchHistory(String filePath, String content) throws FileWriteException {
        try {
            Files.writeString(Path.of(filePath), content);
        } catch (IOException | InvalidPathException e) {
            throw new FileWriteException(filePath, e);
        }
    }
}
