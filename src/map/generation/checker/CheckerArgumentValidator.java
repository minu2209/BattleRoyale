package map.generation.checker;

// --- LIBS ---
import java.util.EnumMap;
import helpers.enums.Axis;
import helpers.enums.Direction;
import map.GridPosition;
import map.MapProblemLog;

/**
 * Checks the arguments of the free space checker. Each wrong one is written to the
 * map log before the exception is thrown.
 */
final class CheckerArgumentValidator {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private CheckerArgumentValidator() {
    }

    // --- FUNCS ---
    /**
     * @throws IllegalArgumentException if the grid is null
     */
    static void validateGrid(Object grid) {
        if (grid == null) {
            throw reject("No grid was assigned to the free space checker");
        }
    }

    /**
     * @throws IllegalArgumentException if an argument is null, or a length or a min
     *                                  is missing for X or Y or is less than 1
     */
    static void validateRoomOutline(GridPosition firstWallOrigin, EnumMap<Axis, Integer> lengths,
            EnumMap<Axis, Integer> minimumLengths, Direction firstDirection) {
        if (firstWallOrigin == null) {
            throw reject("No origin was assigned to the check");
        }
        if (firstDirection == null) {
            throw reject("No first direction was assigned to the check");
        }
        validateAxisValues(lengths, "length");
        validateAxisValues(minimumLengths, "minimum length");
    }

    /**
     * @throws IllegalArgumentException if an argument is null, the base length or
     *                                  the min is less than 1, or the extra length
     *                                  is negative
     */
    static void validateParallelWalls(GridPosition firstWallOrigin, GridPosition secondWallOrigin,
            Direction wallDirection, int baseLength, int minimumLength, WallOfPair wallWithExtraLength,
            int extraLength) {
        if (firstWallOrigin == null) {
            throw reject("No first wall origin was assigned to the check");
        }
        if (secondWallOrigin == null) {
            throw reject("No second wall origin was assigned to the check");
        }
        if (wallDirection == null) {
            throw reject("No wall direction was assigned to the check");
        }
        if (wallWithExtraLength == null) {
            throw reject("No wall was named to have the extra length");
        }
        if (baseLength < 1) {
            throw reject("The base length must be at least 1, but it was " + baseLength);
        }
        if (minimumLength < 1) {
            throw reject("The minimum length must be at least 1, but it was " + minimumLength);
        }
        if (extraLength < 0) {
            throw reject("The extra length cannot be negative, but it was " + extraLength);
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Checks that a map holds a value of at least 1 for X and for Y.
     */
    private static void validateAxisValues(EnumMap<Axis, Integer> valuesByAxis, String valueName) {
        if (valuesByAxis == null) {
            throw reject("No " + valueName + " was assigned to the check");
        }
        for (Axis axis : new Axis[] { Axis.X, Axis.Y }) {
            Integer value = valuesByAxis.get(axis);
            if (value == null) {
                throw reject("The " + valueName + " of axis " + axis + " is missing");
            }
            if (value < 1) {
                throw reject("The " + valueName + " of axis " + axis + " must be at least 1, but it was " + value);
            }
        }
    }

    /**
     * Writes the reason to the map log and returns the exception to throw.
     */
    private static IllegalArgumentException reject(String rejectionReason) {
        return MapProblemLog.logRejectedArgument(FreeSpaceChecker.class, rejectionReason);
    }
}
