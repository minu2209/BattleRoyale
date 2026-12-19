package map.generation;

// --- LIBS ---
import java.util.concurrent.ThreadLocalRandom;
import map.MapProblemLog;

/**
 * Picks the length of a wall: an even number between a min and a max. It knows
 * nothing about the grid or about rooms and hallways, the checker deals with
 * everything else. The min is rounded up to even, unless that would pass the max,
 * and then it is rounded down. The max is rounded down to even. Every even value
 * in between is equally likely.
 */
public class LengthGenerator {
    // --- GLOBAL VARS ---
    private static final int SMALLEST_ALLOWED_MINIMUM = 2;
    private final int lowestLength; // the min made even
    private final int highestLength; // the max made even

    // --- CONSTRUCTORS ---
    /**
     * @throws IllegalArgumentException if the min is less than 2 or the max is less
     *                                  than the min
     */
    public LengthGenerator(int minimumLength, int maximumLength) {
        validateConstructorArguments(minimumLength, maximumLength);

        this.lowestLength = makeMinimumEven(minimumLength, maximumLength);
        this.highestLength = maximumLength - (maximumLength % 2);
    }

    // --- FUNCS ---
    /**
     * Returns an even length from the lowest to the highest, both included. The
     * length is the lowest plus 2 times k, where k is a random whole number from 0
     * up to half of the difference between the highest and the lowest. The upper
     * bound of nextInt is exclusive, so it asks for one more.
     */
    public int pickRandomEvenLength() {
        int possibleStepCount = (this.highestLength - this.lowestLength) / 2;
        int randomStepCount = ThreadLocalRandom.current().nextInt(0, possibleStepCount + 1);

        return this.lowestLength + 2 * randomStepCount;
    }

    // --- HELPER FUNCS ---
    /**
     * Rounds the min up to even. If that passes the max, it is rounded down
     * instead.
     */
    private static int makeMinimumEven(int minimumLength, int maximumLength) {
        int roundedUpMinimum = minimumLength + (minimumLength % 2);
        if (roundedUpMinimum > maximumLength) {
            return minimumLength - (minimumLength % 2);
        }
        return roundedUpMinimum;
    }

    /**
     * Checks the arguments of the constructor. Each wrong one is written to the map
     * log before the exception is thrown.
     */
    private static void validateConstructorArguments(int minimumLength, int maximumLength) {
        if (minimumLength < SMALLEST_ALLOWED_MINIMUM) {
            throw MapProblemLog.logRejectedArgument(LengthGenerator.class,
                    "The minimum length must be at least 2, but it was " + minimumLength);
        }
        if (maximumLength < minimumLength) {
            throw MapProblemLog.logRejectedArgument(LengthGenerator.class,
                    "The maximum length " + maximumLength + " is less than the minimum length " + minimumLength);
        }
    }
}
