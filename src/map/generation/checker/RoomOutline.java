package map.generation.checker;

// --- LIBS ---
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import helpers.enums.Axis;
import helpers.enums.Direction;
import map.GridPosition;

/**
 * Four walls that each start where the previous one ended. A hit on wall 2 or
 * wall 3 can be fixed on either axis. A hit on wall 1 or wall 4 touches the
 * origin corner, so it can only be fixed on the axis the wall runs along.
 */
class RoomOutline implements IOutline {
    // --- GLOBAL VARS ---
    private static final int DIRECTION_INDEX_INCREASE = 5; // walls at directionIndex 0, 5, 10, 15
    private static final int DIRECTION_INDEX_LIMIT = 16;
    private static final int SECOND_WALL_NUMBER = 2;
    private static final int THIRD_WALL_NUMBER = 3;
    private final GridPosition firstWallOrigin;
    private final Direction firstDirection;
    private final AxisFixer axisFixer;

    // --- CONSTRUCTORS ---
    /**
     * Creates an outline from the first wall, its direction and the axis fixer.
     */
    RoomOutline(GridPosition firstWallOrigin, Direction firstDirection, AxisFixer axisFixer) {
        this.firstWallOrigin = firstWallOrigin;
        this.firstDirection = firstDirection;
        this.axisFixer = axisFixer;
    }

    // --- FUNCS ---
    /**
     * Plans the walls of the outline for the given lengths of the room.
     */
    @Override
    public List<PlannedWall> planWalls(EnumMap<Axis, Integer> lengths) {
        List<PlannedWall> walls = new ArrayList<>();
        GridPosition wallOrigin = this.firstWallOrigin;

        for (int directionIndex = 0; directionIndex < DIRECTION_INDEX_LIMIT; directionIndex += DIRECTION_INDEX_INCREASE) {
            Direction wallDirection = this.firstDirection.getDirectionAheadInCycle(directionIndex);
            int wallLength = lengths.get(wallDirection.getAxis());
            PlannedWall wall = new PlannedWall(wallOrigin, wallDirection, wallLength, false);

            walls.add(wall);
            wallOrigin = wall.lastCell();
        }

        return walls;
    }

    /**
     * Measures how to fix each axis when a wall hits something.
     */
    @Override
    public List<AxisFix> measureFixes(WallHit hit, EnumMap<Axis, Integer> lengths) {
        GridPosition farCorner = planWalls(lengths).get(1).lastCell();
        Axis wallAxis = hit.wall().direction().getAxis();

        List<AxisFix> axisFixes = new ArrayList<>();
        axisFixes.add(measureAxisFixAcrossRoom(hit, wallAxis, farCorner, lengths));
        if (canBeFixedOnEitherAxis(hit.wallNumber())) {
            Axis otherAxis = findOtherAxis(wallAxis);
            axisFixes.add(measureAxisFixAcrossRoom(hit, otherAxis, farCorner, lengths));
        }
        return axisFixes;
    }

    // --- HELPER FUNCS ---
    /**
     * Measures the fix on one axis, from the origin corner to the far corner.
     */
    private AxisFix measureAxisFixAcrossRoom(WallHit hit, Axis axis, GridPosition farCorner,
            EnumMap<Axis, Integer> lengths) {
        int originCoordinate = this.firstWallOrigin.coordinateOn(axis);
        int farCoordinate = farCorner.coordinateOn(axis);

        return this.axisFixer.measureAxisFix(hit.cell(), axis, originCoordinate, farCoordinate, lengths.get(axis));
    }

    /**
     * Returns true for the walls whose hit can be fixed on either axis.
     */
    private boolean canBeFixedOnEitherAxis(int wallNumber) {
        if (wallNumber == SECOND_WALL_NUMBER) {
            return true;
        }
        return wallNumber == THIRD_WALL_NUMBER;
    }

    /**
     * Returns the axis that is not the given one.
     */
    private Axis findOtherAxis(Axis axis) {
        if (axis == Axis.X) {
            return Axis.Y;
        }
        return Axis.X;
    }
}
