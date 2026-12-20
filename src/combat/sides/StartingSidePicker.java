package combat.sides;

// --- LIBS ---
import java.util.concurrent.ThreadLocalRandom;

/**
 * Flips the coin that decides which side opens the fight. It has no instances:
 * every function is static. The combat receives the result and does not flip
 * anything itself, so a fight can be started with a fixed side.
 */
public final class StartingSidePicker {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private StartingSidePicker() {
    }

    // --- FUNCS ---
    /**
     * Returns the party or the enemies, each with a 50% chance.
     */
    public static Side pickByCoinFlip() {
        boolean isPartyFirst = ThreadLocalRandom.current().nextBoolean();

        if (isPartyFirst) {
            return Side.PARTY;
        }
        return Side.ENEMIES;
    }
}
