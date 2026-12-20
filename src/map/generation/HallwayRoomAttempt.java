package map.generation;

// --- LIBS ---
import java.util.EnumMap;
import helpers.enums.Axis;

/**
 * The numbers of one try at fitting a room at the end of a hallway. The
 * HallwayRoomPlanner changes three of them from one try to the next, always
 * through this class: how long the hallway is (shorter), the lengths of the room
 * (the ones the space checker passed), and where along the entry wall the doors
 * are (the room slides). The planner only reads them and asks this class to
 * change them.
 */
class HallwayRoomAttempt {
    // --- GLOBAL VARS ---
    private final EnumMap<Axis, Integer> generatedRoomLengths;
    private final Axis entryAxis;
    private int hallwayLength;
    private int entryDoorIndex; // index of the first entry door cell along the entry wall
    private EnumMap<Axis, Integer> roomLengths;

    // --- CONSTRUCTORS ---
    /**
     * Creates an attempt with the hallway length, the room lengths and the entry axis.
     */
    HallwayRoomAttempt(int hallwayLength, EnumMap<Axis, Integer> generatedRoomLengths, Axis entryAxis) {
        this.hallwayLength = hallwayLength;
        this.generatedRoomLengths = generatedRoomLengths;
        this.entryAxis = entryAxis;
        this.roomLengths = new EnumMap<>(generatedRoomLengths);
        this.entryDoorIndex = pickEntryDoorIndexFor(generatedRoomLengths.get(entryAxis));
    }

    // --- FUNCS ---
    /**
     * Makes the hallway shorter and goes back to the generated room lengths, because
     * the room now sits somewhere else.
     */
    void shortenHallwayBy(int cellCount) {
        this.hallwayLength -= cellCount;
        this.roomLengths = new EnumMap<>(this.generatedRoomLengths);
    }

    /**
     * Slides the room along the entry wall, away from an obstacle, by moving the
     * doors further from the wall's origin. Returns false, and changes nothing, when
     * the doors would get too close to the other end.
     */
    boolean trySlideRoomBy(int cellCount) {
        int highestIndex = this.roomLengths.get(this.entryAxis) - MapGenerationSettings.ENTRY_DOOR_END_MARGIN;
        int slidIndex = this.entryDoorIndex + cellCount;
        if (slidIndex > highestIndex) {
            return false;
        }

        this.entryDoorIndex = slidIndex;
        return true;
    }

    /**
     * Takes the lengths the checker passed. Returns true when the doors still fit
     * the entry wall, so the origin stays. Otherwise it picks new doors and returns
     * false, and the room has to be checked again from the new origin.
     */
    boolean adoptCheckedLengths(EnumMap<Axis, Integer> checkedLengths) {
        this.roomLengths = new EnumMap<>(checkedLengths);
        int highestIndex = checkedLengths.get(this.entryAxis) - MapGenerationSettings.ENTRY_DOOR_END_MARGIN;
        if (this.entryDoorIndex <= highestIndex) {
            return true;
        }

        this.entryDoorIndex = RandomInRange.pickBetweenInclusive(
                MapGenerationSettings.ENTRY_DOOR_FIRST_INDEX_MINIMUM, highestIndex);
        return false;
    }

    // --- HELPER FUNCS ---
    /**
     * Picks the index of the first entry door cell: from the minimum to the wall
     * length minus the end margin.
     */
    private static int pickEntryDoorIndexFor(int entryWallLength) {
        int highestIndex = entryWallLength - MapGenerationSettings.ENTRY_DOOR_END_MARGIN;

        return RandomInRange.pickBetweenInclusive(MapGenerationSettings.ENTRY_DOOR_FIRST_INDEX_MINIMUM,
                highestIndex);
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns how many cells long the hallway is.
     */
    int getHallwayLength() {
        return this.hallwayLength;
    }

    /**
     * Returns the index, along the wall, where the entry door goes.
     */
    int getEntryDoorIndex() {
        return this.entryDoorIndex;
    }

    /**
     * Returns the lengths of the room of this attempt, per axis.
     */
    EnumMap<Axis, Integer> getRoomLengths() {
        return this.roomLengths;
    }
}
