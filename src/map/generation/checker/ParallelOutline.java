package map.generation.checker;

// --- LIBS ---
import java.util.EnumMap;
import java.util.List;
import helpers.enums.Axis;
import helpers.enums.Direction;
import map.GridPosition;

/**
 * Two walls that point the same way and do not chain. Only the axis of their
 * direction can be shortened, and the wall that was hit gives the extent. One of
 * the walls can have extra length on top of the base length.
 */
class ParallelOutline implements IOutline {
    // --- GLOBAL VARS ---
    private final GridPosition firstWallOrigin;
    private final GridPosition secondWallOrigin;
    private final Direction wallDirection;
    private final WallOfPair wallWithExtraLength;
    private final int extraLength;
    private final AxisFixer axisFixer;

    // --- CONSTRUCTORS ---
    ParallelOutline(GridPosition firstWallOrigin, GridPosition secondWallOrigin, Direction wallDirection,
            WallOfPair wallWithExtraLength, int extraLength, AxisFixer axisFixer) {
        this.firstWallOrigin = firstWallOrigin;
        this.secondWallOrigin = secondWallOrigin;
        this.wallDirection = wallDirection;
        this.wallWithExtraLength = wallWithExtraLength;
        this.extraLength = extraLength;
        this.axisFixer = axisFixer;
    }

    // --- FUNCS ---
    /**
     * Plans the walls of the outline for the given lengths of the room.
     */
    @Override
    public List<PlannedWall> planWalls(EnumMap<Axis, Integer> lengths) {
        int baseLength = lengths.get(this.wallDirection.getAxis());
        int firstWallLength = baseLength + findExtraLengthOf(WallOfPair.FIRST);
        int secondWallLength = baseLength + findExtraLengthOf(WallOfPair.SECOND);

        PlannedWall firstWall = new PlannedWall(this.firstWallOrigin, this.wallDirection, firstWallLength, true);
        PlannedWall secondWall = new PlannedWall(this.secondWallOrigin, this.wallDirection, secondWallLength, true);

        return List.of(firstWall, secondWall);
    }

    /**
     * Measures how to fix each axis when a wall hits something.
     */
    @Override
    public List<AxisFix> measureFixes(WallHit hit, EnumMap<Axis, Integer> lengths) {
        Axis lengthAxis = this.wallDirection.getAxis();
        int originCoordinate = hit.wall().origin().coordinateOn(lengthAxis);
        int farCoordinate = hit.wall().lastCell().coordinateOn(lengthAxis);

        AxisFix axisFix = this.axisFixer.measureAxisFix(hit.cell(), lengthAxis, originCoordinate, farCoordinate,
                lengths.get(lengthAxis));
        return List.of(axisFix);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the extra length of a wall: the extra for the named wall, 0 for the
     * other.
     */
    private int findExtraLengthOf(WallOfPair wallOfPair) {
        if (this.wallWithExtraLength == wallOfPair) {
            return this.extraLength;
        }
        return 0;
    }
}
