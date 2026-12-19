package map;

// --- LIBS ---
import helpers.enums.Axis;
import helpers.enums.Direction;

/**
 * A position in the map grids. x grows to the east and y grows to the north, so
 * y points up on screen, the same as the movement of the Direction enum.
 */
public record GridPosition(int x, int y) {
    // --- FUNCS ---
    /**
     * Returns the position reached by moving the given number of cells in a
     * direction. The position itself is not changed.
     */
    public GridPosition movedBy(Direction direction, int cellCount) {
        int movedX = this.x + direction.getMovementInX() * cellCount;
        int movedY = this.y + direction.getMovementInY() * cellCount;

        return new GridPosition(movedX, movedY);
    }

    /**
     * Returns the position reached by moving along an axis, where a positive
     * number of cells goes east or north and a negative one goes west or south.
     * The position itself is not changed.
     *
     * @throws IllegalArgumentException if the axis is NONE
     */
    public GridPosition movedAlong(Axis axis, int cellCount) {
        return switch (axis) {
            case X -> new GridPosition(this.x + cellCount, this.y);
            case Y -> new GridPosition(this.x, this.y + cellCount);
            case NONE -> throw MapProblemLog.logRejectedArgument(GridPosition.class,
                    "The axis NONE cannot be moved along");
        };
    }

    /**
     * Returns the coordinate of this position on an axis: x for X and y for Y.
     *
     * @throws IllegalArgumentException if the axis is NONE
     */
    public int coordinateOn(Axis axis) {
        return switch (axis) {
            case X -> this.x;
            case Y -> this.y;
            case NONE -> throw MapProblemLog.logRejectedArgument(GridPosition.class,
                    "The axis NONE has no coordinate");
        };
    }
}
