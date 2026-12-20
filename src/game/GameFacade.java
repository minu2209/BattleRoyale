package game;

import characters.CharacterType;
import exceptions.FileWriteException;
import exceptions.NotEnoughPlayersException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

// == Clase GameFacade =================================================
// Fachada principal del juego: crea la partida, gestiona los turnos y el historial.
public class GameFacade {

    // == Constantes ===================================================
    private static final String BOT_NAME_PREFIX = "Bot-";

    // == Atributos ====================================================
    private Match currentMatch;

    // == Inicio de partida ============================================
    public void startMatch(List<UserSetup> users, int botCount, Difficulty difficulty) throws NotEnoughPlayersException {
        List<Player> players = new ArrayList<>(users.size() + botCount);

        for (UserSetup user : users) {
            players.add(new Player(user.name(), user.characterType().create(user.name()), true));
        }

        for (int i = 1; i <= botCount; i++) {
            String name = BOT_NAME_PREFIX + i;
            players.add(new Player(name, CharacterType.random().create(name), false));
        }

        currentMatch = new Match(players, difficulty);
    }

    // == Turnos =======================================================
    public List<String> nextTurn() {
        return match().executeTurn();
    }

    public void setUserTarget(Player user, characters.Character target) {
        match().setUserTarget(user, target);
    }

    // == Estado de la partida =========================================
    public boolean isMatchFinished() { return match().isFinished(); }
    public Player getWinner() { return match().getWinner(); }
    public List<Player> getAlivePlayers() { return match().getAlivePlayers(); }
    public List<Player> getAllPlayers() { return match().getAllPlayers(); }
    public int getTurnNumber() { return match().getTurnNumber(); }

    // == Historial ====================================================
    public void saveHistoryToFile(String filePath) throws FileWriteException {
        FileManager.writeMatchHistory(filePath, MatchHistory.getInstance().getFullHistory());
    }

    // == Reglas de configuración ======================================
    public static int getMinPlayers() {
        return Match.MIN_PLAYERS;
    }

    // Indica si el nombre tiene el formato reservado para los bots (Bot-1, Bot-2...).
    public static boolean isBotName(String name) {
        return name.matches("(?i)" + Pattern.quote(BOT_NAME_PREFIX) + "\\d+");
    }

    // == Validación interna ===========================================
    // Devuelve la partida actual o lanza un error si no hay ninguna.
    private Match match() {
        if (currentMatch == null) {
            throw new IllegalStateException("No match is active. Please call startMatch() first.");
        }
        return currentMatch;
    }
}
