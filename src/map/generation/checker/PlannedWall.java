package map.generation.checker;

// --- LIBS ---
import helpers.enums.Direction;
import map.GridPosition;

/**
 * A wall that is checked but not created: where it starts, where it points and
 * how long it is. A wall that reads its first cell is one that no other wall
 * ends on.
 */
record PlannedWall(GridPosition origin, Direction direction, int length, boolean readsFirstCell) {
    // --- FUNCS ---
    /**
     * Returns the last cell of the wall, counting the origin as the first.
     */
    GridPosition lastCell() {
        return this.origin.movedBy(this.direction, this.length - 1);
    }
}
