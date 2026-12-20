package game;

import characters.Character;
import exceptions.NotEnoughPlayersException;
import util.RandomUtils;
import weapons.Weapon;

import java.util.*;

// == Clase Match ======================================================
// Controla la partida: turnos, objetivos, mejoras de armas y ganador.
public class Match {

    // == Constantes ===================================================
    static final int MIN_PLAYERS = 2;
    private static final int UPGRADE_INTERVAL = 3;

    // Orden de actuación: de mayor a menor velocidad.
    private static final Comparator<Player> BY_SPEED_DESC = Comparator.comparingInt((Player p) -> p.getCharacter().getSpeed()).reversed();

    // == Atributos ====================================================
    private final List<Player> players;
    private final Difficulty difficulty;
    private final MatchHistory history = MatchHistory.getInstance();
    private final Map<Player, Character> userTargets = new HashMap<>();
    private int turnNumber;
    private boolean finished;
    private Player winner;

    // == Constructor ==================================================
    public Match(List<Player> players, Difficulty difficulty) throws NotEnoughPlayersException {
        int playerCount = (players == null) ? 0 : players.size();
        if (playerCount < MIN_PLAYERS) {
            throw new NotEnoughPlayersException(MIN_PLAYERS, playerCount);
        }

        this.players = List.copyOf(players);
        this.difficulty = difficulty;

        applyDifficultyToBots();
        recordStart();
    }

    // == Preparación ==================================================
    private void applyDifficultyToBots() {
        players.stream().filter(Player::isBot).forEach(p -> p.getCharacter().applyDifficultyBonus(difficulty.getDefenseBonus()));
    }

    private void recordStart() {
        history.reset();
        history.record("Difficulty: " + difficulty.name());
        history.record("Number of Players: " + players.stream().filter(Player::isUserControlled).count());
        history.record("Number of Bots: " + players.stream().filter(Player::isBot).count());

        history.recordTitle("Players");
        for (int i = 0; i < players.size(); i++) {
            if (i > 0) {
                history.record("");
            }
            history.record(players.get(i).toString(true).stripTrailing());
        }

        history.recordTitle("Battle Begins");
    }

    // == Ejecución de turno ===========================================
    // Ejecuta un turno completo y devuelve los mensajes generados.
    public List<String> executeTurn() {
        if (finished) {
            return List.of();
        }

        turnNumber++;
        history.recordTurnHeader(turnNumber);
        List<String> turnLog = new ArrayList<>();
        List<Player> turnOrder = calculateTurnOrder();

        for (Player attacker : turnOrder) {
            if (attacker.isAlive()) {
                playTurn(attacker, turnOrder, turnLog);
            }
        }

        if (turnNumber % UPGRADE_INTERVAL == 0) {
            upgradeWeapons(turnLog);
        }

        userTargets.clear();
        checkWinner();
        return turnLog;
    }

    // Ordena a los vivos por velocidad; los empates se deciden al azar.
    private List<Player> calculateTurnOrder() {
        List<Player> order = new ArrayList<>(getAlivePlayers());
        RandomUtils.shuffle(order);
        order.sort(BY_SPEED_DESC);
        return order;
    }

    // Acción de un jugador dentro del turno.
    private void playTurn(Player attacker, List<Player> turnOrder, List<String> turnLog) {
        Character character = attacker.getCharacter();

        if (!character.canAct()) {
            character.loseTurn();
            report(turnLog, character.getName() + " is stunned, misses its turn");
            return;
        }

        List<Character> targets = resolveTargets(attacker, turnOrder);
        if (!targets.isEmpty()) {
            report(turnLog, character.performAttack(targets));
        }
    }

    // Mejora el arma de los supervivientes.
    private void upgradeWeapons(List<String> turnLog) {
        report(turnLog, "");

        for (Player player : getAlivePlayers()) {
            Weapon weapon = player.getCharacter().getWeapon();
            if (weapon.checkModification()) {
                weapon.modify();
                report(turnLog, "⚔ " + player.getPlayerName() + "'s " + weapon.getName() + " upgraded to level " + weapon.getModificationLevel() + "! (dmg: " + weapon.getBaseDamage() + ")");
            }
        }
    }

    // Guarda un mensaje en el turno actual y en el historial.
    private void report(List<String> turnLog, String message) {
        turnLog.add(message);
        history.record(message);
    }

    // == Selección de objetivos =======================================
    private List<Character> resolveTargets(Player attacker, List<Player> turnOrder) {
        List<Player> enemies = turnOrder.stream().filter(p -> p != attacker && p.isAlive()).toList();

        if (enemies.isEmpty()) {
            return List.of();
        }

        // Ataque en área: golpea a todos.
        if (attacker.getCharacter().getAttackStrategy().isAreaAttack()) {
            return enemies.stream().map(Player::getCharacter).toList();
        }

        // Objetivo elegido por el usuario, si sigue vivo.
        Character chosen = userTargets.get(attacker);
        if (chosen != null && chosen.isAlive()) {
            return List.of(chosen);
        }

        // Por defecto (bots): el enemigo con menos vida.
        return List.of(Collections.min(enemies).getCharacter());
    }

    // == Comprobación de ganador ======================================
    private void checkWinner() {
        List<Player> alive = getAlivePlayers();
        if (alive.size() == 1) {
            finished = true;
            winner = alive.getFirst();
            history.recordTitle("Winner");
            history.record(winner.toString());
        } else if (alive.isEmpty()) {
            finished = true;
            history.recordTitle("Draw");
            history.record("Everyone was eliminated at the same time");
        }
    }

    // == Setters ======================================================
    public void setUserTarget(Player user, Character target) {
        userTargets.put(user, target);
    }

    // == Getters ======================================================
    public List<Player> getAlivePlayers() {
        return players.stream().filter(Player::isAlive).toList();
    }

    public List<Player> getAllPlayers() { return players; }
    public boolean isFinished() { return finished; }
    public Player getWinner() { return winner; }
    public int getTurnNumber() { return turnNumber; }
}
