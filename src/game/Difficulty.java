package game;

// == Enumeración Difficulty ===========================================
// Niveles de dificultad y su bonus de defensa para los bots.
public enum Difficulty {

    // == Niveles ======================================================
    EASY(0),
    NORMAL(2),
    HARD(5);

    // == Atributos ====================================================
    private final int defenseBonus;

    // == Constructor ==================================================
    Difficulty(int defenseBonus) {
        this.defenseBonus = defenseBonus;
    }

    // == Getters ======================================================
    public int getDefenseBonus() { return defenseBonus; }
}
