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
    private static final int SMALLEST_HALLWAY_SHORTENING = 2;
    private final FreeSpaceChecker freeSpaceChecker;
    private final LengthGenerator roomLengthGenerator = new LengthGenerator(
            MapGenerationSettings.ROOM_MINIMUM_LENGTH, MapGenerationSettings.ROOM_MAXIMUM_LENGTH);
    private final EnumMap<Axis, Integer> roomMinimumLengths = new EnumMap<>(Axis.class);

    // --- CONSTRUCTORS ---
    /**
     * Creates a planner that checks free space with the given checker.
     */
    HallwayRoomPlanner(FreeSpaceChecker freeSpaceChecker) {
        this.freeSpaceChecker = freeSpaceChecker;
        this.roomMinimumLengths.put(Axis.X, MapGenerationSettings.ROOM_MINIMUM_LENGTH);
        this.roomMinimumLengths.put(Axis.Y, MapGenerationSettings.ROOM_MINIMUM_LENGTH);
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
        HallwayRoomAttempt attempt = new HallwayRoomAttempt(fittingHallwayLength, pickRoomLengths(),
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
        HallwayEnd hallwayEnd = start.findEnd(attempt.getHallwayLength());
        GridPosition firstEntryDoorCell = hallwayEnd.findFirstEntryDoorCell();
        GridPosition roomOrigin = firstEntryDoorCell.movedBy(roomFirstDirection.getOppositeDirection(),
                attempt.getEntryDoorIndex());
        EnumMap<Axis, Integer> checkedLengths = this.freeSpaceChecker.checkRoomOutline(roomOrigin,
                attempt.getRoomLengths(), this.roomMinimumLengths, roomFirstDirection);

        if (CheckedLengths.hasAnyAxisFailed(checkedLengths)) {
            reactToFailure(start, attempt, checkedLengths, roomFirstDirection.getAxis());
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
     * A failure along the hallway's axis shortens the hallway by the distance the
     * checker found. A failure along the entry axis slides the room away by that
     * distance, and when it cannot slide, shortens the hallway by 2.
     */
    private void reactToFailure(HallwayStart start, HallwayRoomAttempt attempt,
            EnumMap<Axis, Integer> checkedLengths, Axis entryAxis) {
        Axis hallwayAxis = start.heading().getAxis();
        if (CheckedLengths.hasAxisFailed(checkedLengths, hallwayAxis)) {
            int distance = CheckedLengths.getFailureDistance(checkedLengths, hallwayAxis);
            attempt.shortenHallwayBy(Math.max(SMALLEST_HALLWAY_SHORTENING, roundDownToEven(distance)));
            return;
        }

        int slideDistance = roundUpToEven(CheckedLengths.getFailureDistance(checkedLengths, entryAxis));
        boolean wasRoomSlid = attempt.trySlideRoomBy(slideDistance);
        if (!wasRoomSlid) {
            attempt.shortenHallwayBy(SMALLEST_HALLWAY_SHORTENING);
        }
    }

    /**
     * Picks an even length between the room's min and max for each axis.
     */
    private EnumMap<Axis, Integer> pickRoomLengths() {
        EnumMap<Axis, Integer> roomLengths = new EnumMap<>(Axis.class);

        roomLengths.put(Axis.X, this.roomLengthGenerator.pickRandomEvenLength());
        roomLengths.put(Axis.Y, this.roomLengthGenerator.pickRandomEvenLength());
        return roomLengths;
    }

    /**
     * Rounds the number down to the nearest even number.
     */
    private int roundDownToEven(int number) {
        return number - (number % 2);
    }

    /**
     * Rounds the number up to the nearest even number.
     */
    private int roundUpToEven(int number) {
        return number + (number % 2);
    }
}
