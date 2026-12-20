package exceptions;

// == Excepción NotEnoughPlayersException ==============================
// Se lanza cuando no hay suficientes jugadores para empezar la partida.
public class NotEnoughPlayersException extends GameException {

    // == Constructor ==================================================
    public NotEnoughPlayersException(int required, int provided) {
        super("Not enough players: " + required + " required, but only " + provided + " provided.");
    }
}
