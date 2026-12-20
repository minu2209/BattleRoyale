package map.generation;

// --- LIBS ---
import java.util.EnumMap;
import helpers.enums.Axis;

/**
 * Picks the lengths of the rooms and knows the smallest length a room may have.
 * The placer of the first room and the planner of the hallways share one of these,
 * so both follow the same rules for the size of a room.
 */
class RoomLengthPicker {
    // --- GLOBAL VARS ---
    private final LengthGenerator roomLengthGenerator = new LengthGenerator(
            MapGenerationSettings.ROOM_MINIMUM_LENGTH, MapGenerationSettings.ROOM_MAXIMUM_LENGTH);
    private final EnumMap<Axis, Integer> minimumRoomLengths = new EnumMap<>(Axis.class);

    // --- CONSTRUCTORS ---
    /**
     * Creates a picker whose minimum is the same on both axes.
     */
    RoomLengthPicker() {
        this.minimumRoomLengths.put(Axis.X, MapGenerationSettings.ROOM_MINIMUM_LENGTH);
        this.minimumRoomLengths.put(Axis.Y, MapGenerationSettings.ROOM_MINIMUM_LENGTH);
    }

    // --- FUNCS ---
    /**
     * Picks an even length between the room's min and max for each axis.
     */
    EnumMap<Axis, Integer> pickRoomLengths() {
        EnumMap<Axis, Integer> roomLengths = new EnumMap<>(Axis.class);

        roomLengths.put(Axis.X, this.roomLengthGenerator.pickRandomEvenLength());
        roomLengths.put(Axis.Y, this.roomLengthGenerator.pickRandomEvenLength());
        return roomLengths;
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns a copy of the smallest length a room may have on each axis.
     */
    EnumMap<Axis, Integer> getMinimumRoomLengths() {
        return new EnumMap<>(this.minimumRoomLengths);
    }
}
