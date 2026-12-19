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
    private final LengthGenerator roomLengthGenerator = new LengthGenerator(
            MapGenerationSettings.ROOM_MINIMUM_LENGTH, MapGenerationSettings.ROOM_MAXIMUM_LENGTH);
    private final EnumMap<Axis, Integer> roomMinimumLengths = new EnumMap<>(Axis.class);

    // --- CONSTRUCTORS ---
    /**
     * Creates a placer that checks free space with the given checker.
     */
    FirstRoomPlacer(FreeSpaceChecker freeSpaceChecker) {
        this.freeSpaceChecker = freeSpaceChecker;
        this.roomMinimumLengths.put(Axis.X, MapGenerationSettings.ROOM_MINIMUM_LENGTH);
        this.roomMinimumLengths.put(Axis.Y, MapGenerationSettings.ROOM_MINIMUM_LENGTH);
    }

    // --- FUNCS ---
    /**
     * Returns the first room, or null when no place was found within the attempt
     * limit. The first room has no entry doors, so its entry axis is NONE.
     */
    Room placeFirstRoom() {
        for (int attempt = 0; attempt < MapGenerationSettings.FIRST_ROOM_ATTEMPT_LIMIT; attempt++) {
            GridPosition origin = pickRandomOrigin();
            EnumMap<Axis, Integer> checkedLengths = this.freeSpaceChecker.checkRoomOutline(origin, pickRoomLengths(),
                    this.roomMinimumLengths, FIRST_DIRECTION);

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

    /**
     * Picks a random length for every axis of the first room.
     */
    private EnumMap<Axis, Integer> pickRoomLengths() {
        EnumMap<Axis, Integer> roomLengths = new EnumMap<>(Axis.class);

        roomLengths.put(Axis.X, this.roomLengthGenerator.pickRandomEvenLength());
        roomLengths.put(Axis.Y, this.roomLengthGenerator.pickRandomEvenLength());
        return roomLengths;
    }
}
