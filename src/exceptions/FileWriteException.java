package exceptions;

// == Excepción FileWriteException =====================================
// Error al escribir un fichero del juego.
public class FileWriteException extends GameException {

    // == Constructor ==================================================
    public FileWriteException(String filePath, Throwable cause) {
        super("Error writing file: " + filePath, cause);
    }
}
