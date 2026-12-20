package combat.sides;

/**
 * The two sides of a fight: the party (the human players) and the enemies (one
 * enemy group). Every combatant belongs to exactly one of them.
 */
public enum Side {
    PARTY,
    ENEMIES;

    // --- FUNCS ---
    /**
     * Returns the side this one fights against.
     */
    public Side getOpposingSide() {
        return switch (this) {
            case PARTY -> ENEMIES;
            case ENEMIES -> PARTY;
        };
    }
}
