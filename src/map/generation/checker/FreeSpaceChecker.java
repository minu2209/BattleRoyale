package map.generation.checker;

// --- LIBS ---
import java.util.EnumMap;
import java.util.List;
import helpers.enums.Axis;
import helpers.enums.Direction;
import map.Cell;
import map.GridPosition;

/**
 * Checks that an outline of walls fits in free space, and shortens it when it
 * does not. It knows nothing about walls, rooms or hallways: it receives origins,
 * lengths and a direction, and it only reads the grid. It creates nothing and
 * writes nothing.
 * <p>
 * There are two public checks over one shared loop: checkRoomOutline for four
 * walls where each starts where the previous one ended, and checkParallelWalls
 * for two walls that do not chain.
 * <p>
 * The answer is an EnumMap keyed by axis. A positive value is a valid length for
 * that axis, the one passed in or a shorter one. A negative value means that
 * axis failed, and its size is the distance the checker found. Zero never
 * appears. An axis the check does not use is absent from the answer. Read it with
 * CheckedLengths.
 * <p>
 * A cell is free when it is inside the grid and the grid holds null there.
 */
public class FreeSpaceChecker {
    // --- GLOBAL VARS ---
    private final FreeCellReader freeCellReader;
    private final AxisFixer axisFixer;

    // --- CONSTRUCTORS ---
    /**
     * Creates a checker that reads the given grid. The grid is never changed.
     *
     * @throws IllegalArgumentException if the grid is null
     */
    public FreeSpaceChecker(Cell[][] grid) {
        CheckerArgumentValidator.validateGrid(grid);

        this.freeCellReader = new FreeCellReader(grid);
        this.axisFixer = new AxisFixer(this.freeCellReader);
    }

    // --- FUNCS ---
    /**
     * Checks four walls that each start where the previous one ended, and returns
     * the lengths that fit. The direction of each wall is the first direction moved
     * ahead in the Direction cycle by a directionIndex that goes up by 5 after each
     * wall. On a hit the checker shortens an axis and starts again from the first
     * wall, until a whole pass finds nothing or an axis cannot be shortened. The
     * lengths passed in are not changed. The answer holds X and Y.
     *
     * @throws IllegalArgumentException if an argument is null, or a length or a min
     *                                  is missing for X or Y or is less than 1
     */
    public EnumMap<Axis, Integer> checkRoomOutline(GridPosition firstWallOrigin, EnumMap<Axis, Integer> lengths,
            EnumMap<Axis, Integer> minimumLengths, Direction firstDirection) {
        CheckerArgumentValidator.validateRoomOutline(firstWallOrigin, lengths, minimumLengths, firstDirection);

        IOutline roomOutline = new RoomOutline(firstWallOrigin, firstDirection, this.axisFixer);
        return runChecks(roomOutline, lengths, minimumLengths);
    }

    /**
     * Checks two parallel walls that point the same way and do not start where the
     * other ends, and returns the length that fits. The walls have the base length,
     * and the wall named by wallWithExtraLength has the extra length on top. When
     * the base length is shortened, both walls shrink by the same amount, so the
     * extra stays. The min applies to the base length. Cell 0 of each wall is read
     * too, because no other wall ends there. The answer holds only the axis of the
     * direction.
     *
     * @throws IllegalArgumentException if an argument is null, the base length or
     *                                  the min is less than 1, or the extra length
     *                                  is negative
     */
    public EnumMap<Axis, Integer> checkParallelWalls(GridPosition firstWallOrigin, GridPosition secondWallOrigin,
            Direction wallDirection, int baseLength, int minimumLength, WallOfPair wallWithExtraLength,
            int extraLength) {
        CheckerArgumentValidator.validateParallelWalls(firstWallOrigin, secondWallOrigin, wallDirection, baseLength,
                minimumLength, wallWithExtraLength, extraLength);

        Axis lengthAxis = wallDirection.getAxis();
        EnumMap<Axis, Integer> lengths = new EnumMap<>(Axis.class);
        lengths.put(lengthAxis, baseLength);
        EnumMap<Axis, Integer> minimumLengths = new EnumMap<>(Axis.class);
        minimumLengths.put(lengthAxis, minimumLength);

        IOutline parallelOutline = new ParallelOutline(firstWallOrigin, secondWallOrigin, wallDirection,
                wallWithExtraLength, extraLength, this.axisFixer);
        return runChecks(parallelOutline, lengths, minimumLengths);
    }

    // --- HELPER FUNCS ---
    /**
     * The loop shared by both checks. It plans the walls, looks for a hit, and on a
     * hit applies the best fix and plans again, until a pass finds nothing or an
     * axis cannot be fixed. Lengths only shrink, so it always ends.
     */
    private EnumMap<Axis, Integer> runChecks(IOutline outline, EnumMap<Axis, Integer> lengths,
            EnumMap<Axis, Integer> minimumLengths) {
        EnumMap<Axis, Integer> currentLengths = new EnumMap<>(lengths);
        WallHit hit = this.freeCellReader.findFirstHit(outline.planWalls(currentLengths));

        while (hit != null) {
            List<AxisFix> axisFixes = outline.measureFixes(hit, currentLengths);
            EnumMap<Axis, Integer> lengthsAfterFix = this.axisFixer.applyBestFix(axisFixes, currentLengths,
                    minimumLengths);
            if (CheckedLengths.hasAnyAxisFailed(lengthsAfterFix)) {
                return lengthsAfterFix;
            }
            currentLengths = lengthsAfterFix;
            hit = this.freeCellReader.findFirstHit(outline.planWalls(currentLengths));
        }

        return currentLengths;
    }
}
