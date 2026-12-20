package map.generation;

// --- LIBS ---
import java.util.EnumMap;
import helpers.enums.Axis;
import helpers.enums.Direction;
import map.GridPosition;
import map.generation.checker.CheckedLengths;
import map.generation.checker.FreeSpaceChecker;
import map.generation.checker.WallOfPair;

/**
 * Finds a hallway and a room at its end that fit, retrying when they do not. A
 * room that fails along the hallway's axis makes the hallway shorter by the
 * distance the checker found. A room that fails along the entry wall's axis first
 * slides along that wall, and when it cannot, the hallway gets shorter by 2. When
 * the hallway falls below its min there is no plan.
 */
class HallwayRoomPlanner {
    // --- GLOBAL VARS ---
    private static final int NO_HALLWAY_LENGTH = 0;
    private final FreeSpaceChecker freeSpaceChecker;
    private final RoomLengthPicker roomLengthPicker;

    // --- CONSTRUCTORS ---
    /**
     * Creates a planner that checks free space with the given checker and picks the
     * room lengths with the given picker.
     */
    HallwayRoomPlanner(FreeSpaceChecker freeSpaceChecker, RoomLengthPicker roomLengthPicker) {
        this.freeSpaceChecker = freeSpaceChecker;
        this.roomLengthPicker = roomLengthPicker;
    }

    // --- FUNCS ---
    /**
     * Returns a plan, or null when no hallway and room fit from this start.
     */
    HallwayRoomPlan plan(HallwayStart start, int firstHallwayLength) {
        int fittingHallwayLength = findFittingHallwayLength(start, firstHallwayLength);
        if (fittingHallwayLength == NO_HALLWAY_LENGTH) {
            return null;
        }

        Direction roomFirstDirection = start.towardSecondWall();
        EnumMap<Axis, Integer> pickedLengths = this.roomLengthPicker.pickRoomLengths();
        HallwayRoomAttempt attempt = new HallwayRoomAttempt(fittingHallwayLength, pickedLengths,
                roomFirstDirection.getAxis());
        while (attempt.getHallwayLength() >= MapGenerationSettings.HALLWAY_MINIMUM_LENGTH) {
            HallwayRoomPlan plan = tryToPlaceRoom(start, attempt, roomFirstDirection);
            if (plan != null) {
                return plan;
            }
        }

        return null;
    }

    // --- HELPER FUNCS ---
    /**
     * Checks the hallway alone and returns the length that fits, or
     * NO_HALLWAY_LENGTH when it fits no longer than its min.
     */
    private int findFittingHallwayLength(HallwayStart start, int hallwayLength) {
        Axis lengthAxis = start.heading().getAxis();
        EnumMap<Axis, Integer> checkedLengths = this.freeSpaceChecker.checkParallelWalls(start.firstWallOrigin(),
                start.secondWallOrigin(), start.heading(), hallwayLength, MapGenerationSettings.HALLWAY_MINIMUM_LENGTH,
                WallOfPair.FIRST, 0);

        if (CheckedLengths.hasAxisFailed(checkedLengths, lengthAxis)) {
            return NO_HALLWAY_LENGTH;
        }
        return checkedLengths.get(lengthAxis);
    }

    /**
     * Checks the room once. Returns the plan when it fits and its origin stays, and
     * null when the attempt was changed and has to be tried again.
     */
    private HallwayRoomPlan tryToPlaceRoom(HallwayStart start, HallwayRoomAttempt attempt,
            Direction roomFirstDirection) {
        GridPosition firstEntryDoorCell = start.findEnd(attempt.getHallwayLength()).findFirstEntryDoorCell();
        GridPosition roomOrigin = findRoomOrigin(firstEntryDoorCell, attempt, roomFirstDirection);
        EnumMap<Axis, Integer> checkedLengths = checkRoomOutline(roomOrigin, attempt, roomFirstDirection);

        if (CheckedLengths.hasAnyAxisFailed(checkedLengths)) {
            Axis hallwayAxis = start.heading().getAxis();

            HallwayRoomAttemptAdjuster.adjustAfterFailure(attempt, checkedLengths, hallwayAxis,
                    roomFirstDirection.getAxis());
            return null;
        }
        boolean isOriginUnchanged = attempt.adoptCheckedLengths(checkedLengths);
        if (!isOriginUnchanged) {
            return null;
        }
        return new HallwayRoomPlan(attempt.getHallwayLength(), roomOrigin, checkedLengths, firstEntryDoorCell,
                roomFirstDirection);
    }

    /**
     * The room starts behind the first entry door cell, as many cells along the
     * entry wall as the door index of the attempt says.
     */
    private GridPosition findRoomOrigin(GridPosition firstEntryDoorCell, HallwayRoomAttempt attempt,
            Direction roomFirstDirection) {
        Direction towardRoomStart = roomFirstDirection.getOppositeDirection();

        return firstEntryDoorCell.movedBy(towardRoomStart, attempt.getEntryDoorIndex());
    }

    /**
     * Asks the space checker whether the room of the attempt fits at the origin,
     * and returns the lengths it passed or the failure distances it found.
     */
    private EnumMap<Axis, Integer> checkRoomOutline(GridPosition roomOrigin, HallwayRoomAttempt attempt,
            Direction roomFirstDirection) {
        EnumMap<Axis, Integer> minimumRoomLengths = this.roomLengthPicker.getMinimumRoomLengths();

        return this.freeSpaceChecker.checkRoomOutline(roomOrigin, attempt.getRoomLengths(), minimumRoomLengths,
                roomFirstDirection);
    }
}
