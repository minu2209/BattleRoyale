package map.generation;

// --- LIBS ---
import helpers.enums.Direction;
import map.GridPosition;
import map.MapProblemLog;

/**
 * Checks the arguments of a WallLine. Each wrong one is written to the map log
 * before the exception is thrown.
 */
final class WallLineArgumentValidator {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private WallLineArgumentValidator() {
    }

    // --- FUNCS ---
    /**
     * @throws IllegalArgumentException if the tail or the direction is null, or
     *                                  the length is less than 1
     */
    static void validateConstructorArguments(GridPosition tail, Direction direction, int length) {
        if (tail == null) {
            throw MapProblemLog.logRejectedArgument(WallLine.class, "No tail was assigned to the wall line");
        }
        if (direction == null) {
            throw MapProblemLog.logRejectedArgument(WallLine.class, "No direction was assigned to the wall line");
        }
        if (length < 1) {
            throw MapProblemLog.logRejectedArgument(WallLine.class,
                    "The wall line length must be at least 1, but it was " + length);
        }
    }
}
