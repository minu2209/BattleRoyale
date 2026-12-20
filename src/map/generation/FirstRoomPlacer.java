package map.generation;

// --- LIBS ---
import java.util.EnumMap;
import helpers.enums.Axis;
import helpers.enums.Direction;
import map.GridPosition;
import map.generation.checker.CheckedLengths;
import map.generation.checker.FreeSpaceChecker;

/**
 * Finds the first room: a random origin and random lengths, checked against the
 * grid. A room that does not fit is tried again somewhere else, up to a limit.
 */
class FirstRoomPlacer {
    // --- GLOBAL VARS ---
    private static final Direction FIRST_DIRECTION = Direction.SOUTH;
    private final FreeSpaceChecker freeSpaceChecker;
    private final RoomLengthPicker roomLengthPicker;

    // --- CONSTRUCTORS ---
    /**
     * Creates a placer that checks free space with the given checker and picks the
     * room lengths with the given picker.
     */
    FirstRoomPlacer(FreeSpaceChecker freeSpaceChecker, RoomLengthPicker roomLengthPicker) {
        this.freeSpaceChecker = freeSpaceChecker;
        this.roomLengthPicker = roomLengthPicker;
    }

    // --- FUNCS ---
    /**
     * Returns the first room, or null when no place was found within the attempt
     * limit. The first room has no entry doors, so its entry axis is NONE.
     */
    Room placeFirstRoom() {
        EnumMap<Axis, Integer> minimumRoomLengths = this.roomLengthPicker.getMinimumRoomLengths();

        for (int attempt = 0; attempt < MapGenerationSettings.FIRST_ROOM_ATTEMPT_LIMIT; attempt++) {
            GridPosition origin = pickRandomOrigin();
            EnumMap<Axis, Integer> pickedLengths = this.roomLengthPicker.pickRoomLengths();
            EnumMap<Axis, Integer> checkedLengths = this.freeSpaceChecker.checkRoomOutline(origin, pickedLengths,
                    minimumRoomLengths, FIRST_DIRECTION);

            if (!CheckedLengths.hasAnyAxisFailed(checkedLengths)) {
                return new Room(origin, FIRST_DIRECTION, checkedLengths, Axis.NONE);
            }
        }

        return null;
    }

    // --- HELPER FUNCS ---
    /**
     * Picks a random origin for the first room, inside the free area.
     */
    private GridPosition pickRandomOrigin() {
        int highestIndex = MapGenerationSettings.GRID_SIZE - 1;
        int columnIndex = RandomInRange.pickBetweenInclusive(0, highestIndex);
        int rowIndex = RandomInRange.pickBetweenInclusive(0, highestIndex);

        return new GridPosition(columnIndex, rowIndex);
    }
}
