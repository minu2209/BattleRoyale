package map.generation;

// --- LIBS ---
import java.util.EnumMap;
import helpers.enums.Axis;
import map.generation.checker.CheckedLengths;

/**
 * Changes a failed attempt of the HallwayRoomPlanner so the next try can fit.
 * Along the hallway's axis the hallway gets shorter by the distance the space
 * checker found. Along the entry wall's axis the room slides away by that
 * distance, and when it cannot slide the hallway gets shorter by the smallest
 * amount. It has no instances: every function is static.
 */
final class HallwayRoomAttemptAdjuster {
    // --- GLOBAL VARS ---
    private static final int SMALLEST_HALLWAY_SHORTENING = 2;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private HallwayRoomAttemptAdjuster() {
    }

    // --- FUNCS ---
    /**
     * Changes the attempt after a failure, depending on the axis that failed.
     */
    static void adjustAfterFailure(HallwayRoomAttempt attempt, EnumMap<Axis, Integer> checkedLengths,
            Axis hallwayAxis, Axis entryAxis) {
        if (CheckedLengths.hasAxisFailed(checkedLengths, hallwayAxis)) {
            shortenHallwayByTheFailureDistance(attempt, checkedLengths, hallwayAxis);
            return;
        }
        slideRoomOrShortenHallway(attempt, checkedLengths, entryAxis);
    }

    // --- HELPER FUNCS ---
    /**
     * Makes the hallway shorter by the distance the checker found, rounded down to
     * an even number, and never by less than the smallest shortening.
     */
    private static void shortenHallwayByTheFailureDistance(HallwayRoomAttempt attempt,
            EnumMap<Axis, Integer> checkedLengths, Axis hallwayAxis) {
        int failureDistance = CheckedLengths.getFailureDistance(checkedLengths, hallwayAxis);
        int evenDistance = roundDownToEven(failureDistance);

        attempt.shortenHallwayBy(Math.max(SMALLEST_HALLWAY_SHORTENING, evenDistance));
    }

    /**
     * Slides the room along the entry wall by the failure distance, rounded up to
     * an even number. When the room cannot slide, the hallway gets shorter instead.
     */
    private static void slideRoomOrShortenHallway(HallwayRoomAttempt attempt, EnumMap<Axis, Integer> checkedLengths,
            Axis entryAxis) {
        int failureDistance = CheckedLengths.getFailureDistance(checkedLengths, entryAxis);
        int slideDistance = roundUpToEven(failureDistance);
        boolean wasRoomSlid = attempt.trySlideRoomBy(slideDistance);

        if (!wasRoomSlid) {
            attempt.shortenHallwayBy(SMALLEST_HALLWAY_SHORTENING);
        }
    }

    /**
     * Rounds the number down to the nearest even number.
     */
    private static int roundDownToEven(int number) {
        return number - (number % 2);
    }

    /**
     * Rounds the number up to the nearest even number.
     */
    private static int roundUpToEven(int number) {
        return number + (number % 2);
    }
}
