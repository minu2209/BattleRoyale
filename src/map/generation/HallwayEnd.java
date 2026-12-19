package map.generation;

// --- LIBS ---
import helpers.enums.Direction;
import map.GridPosition;

/**
 * Where a hallway ends: the last cell of its first wall, the way it heads, and the
 * direction that leads from its first wall to its second wall.
 */
record HallwayEnd(GridPosition firstWallHead, Direction heading, Direction towardSecondWall) {
    // --- FUNCS ---
    /**
     * Returns the first of the two entry door cells of the room built after the
     * hallway: the head of the first wall stepped 1 forward and 1 toward the second
     * wall. The second door cell is the next one in the direction toward the second
     * wall.
     */
    GridPosition findFirstEntryDoorCell() {
        return this.firstWallHead.movedBy(this.heading, 1).movedBy(this.towardSecondWall, 1);
    }
}
