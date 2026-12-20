package game;

import characters.Character;

// == Clase Player =====================================================
// Representa a un participante de la partida (usuario o bot).
public class Player implements Comparable<Player> {

    // == Atributos ====================================================
    private final String playerName;
    private final Character character;
    private final boolean userControlled;

    // == Constructor ==================================================
    public Player(String playerName, Character character, boolean userControlled) {
        this.playerName = playerName;
        this.character = character;
        this.userControlled = userControlled;
    }

    // == Getters ======================================================
    public String getPlayerName() { return playerName; }
    public Character getCharacter() { return character; }
    public boolean isUserControlled() { return userControlled; }
    public boolean isBot() { return !userControlled; }
    public boolean isAlive() { return character.isAlive(); }

    // == Representación textual =======================================
    public String toString(boolean detailed) {
        return (userControlled ? "[Player] " : "[Bot] ") + playerName + " -> " + character.toString(detailed);
    }

    @Override
    public String toString() {
        return toString(false);
    }

    // == Ordenación ===================================================
    // Ordena por la vida actual de su personaje.
    @Override
    public int compareTo(Player other) {
        return character.compareTo(other.character);
    }
}
