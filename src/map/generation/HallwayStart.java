package map.generation;

// --- LIBS ---
import helpers.enums.Direction;
import map.GridPosition;

/**
 * Where a hallway starts and which way it goes, worked out from the exit wall and
 * its first door cell. The hallway goes away from the wall: the direction 3 ahead
 * of the wall's own direction in the cycle (the left wall is drawn SOUTH and its
 * hallway goes WEST). The walls start beside the doors and are 3 apart.
 */
record HallwayStart(Direction heading, Direction towardSecondWall, GridPosition firstWallOrigin,
        GridPosition secondWallOrigin) {
    // --- GLOBAL VARS ---
    private static final int POSITIONS_AHEAD_TO_LEAVE_THE_WALL = 3;

    // --- FUNCS ---
    /**
     * The first wall starts at the first cell outside the second door, shifted 1
     * along the exit wall's direction. The second wall starts 3 cells away on the
     * other side.
     */
    static HallwayStart fromExitDoors(WallLine exitWall, GridPosition firstDoorCell) {
        Direction exitWallDirection = exitWall.getDirection();
        Direction heading = exitWallDirection.getDirectionAheadInCycle(POSITIONS_AHEAD_TO_LEAVE_THE_WALL);
        Direction towardSecondWall = exitWallDirection.getOppositeDirection();
        GridPosition secondDoorCell = firstDoorCell.movedBy(exitWallDirection, 1);

        GridPosition firstWallOrigin = secondDoorCell.movedBy(heading, 1).movedBy(exitWallDirection, 1);
        GridPosition secondWallOrigin = firstWallOrigin.movedBy(towardSecondWall,
                MapGenerationSettings.HALLWAY_WALL_SPACING);
        return new HallwayStart(heading, towardSecondWall, firstWallOrigin, secondWallOrigin);
    }

    /**
     * Returns where a straight hallway of the given length ends.
     */
    HallwayEnd findEnd(int hallwayLength) {
        GridPosition firstWallHead = this.firstWallOrigin.movedBy(this.heading, hallwayLength - 1);

        return new HallwayEnd(firstWallHead, this.heading, this.towardSecondWall);
    }
}
