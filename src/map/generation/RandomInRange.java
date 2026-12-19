package map.generation;

// --- LIBS ---
import java.util.concurrent.ThreadLocalRandom;
import map.MapProblemLog;

/**
 * Picks a random whole number inside a range, both ends included.
 */
final class RandomInRange {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private RandomInRange() {
    }

    // --- FUNCS ---
    /**
     * @throws IllegalArgumentException if the highest number is less than the
     *                                  lowest
     */
    static int pickBetweenInclusive(int lowest, int highest) {
        if (highest < lowest) {
            throw MapProblemLog.logRejectedArgument(RandomInRange.class,
                    "The highest number " + highest + " is less than the lowest number " + lowest);
        }
        return ThreadLocalRandom.current().nextInt(lowest, highest + 1);
    }
}
