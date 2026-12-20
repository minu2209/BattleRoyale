package exceptions;

// == Excepción GameException ==========================================
// Excepción base del juego.
public class GameException extends Exception {

    // == Constructores ================================================
    public GameException(String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
