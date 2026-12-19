package map.generation;

/**
 * The numbers of the map generation, all in one place. Every length is even, and
 * they can be changed here without touching the logic.
 */
public final class MapGenerationSettings {
    // --- GLOBAL VARS ---
    /** The grid is a square, so this is the size of both axes. */
    public static final int GRID_SIZE = 60;
    public static final int ROOM_MINIMUM_LENGTH = 8;
    public static final int ROOM_MAXIMUM_LENGTH = 16;
    public static final int HALLWAY_MINIMUM_LENGTH = 4;
    public static final int HALLWAY_MAXIMUM_LENGTH = 12;
    /** Distance between the two walls of a straight hallway: the wall, 2 floor cells, the wall. */
    public static final int HALLWAY_WALL_SPACING = 3;
    public static final int FIRST_ROOM_ATTEMPT_LIMIT = 100;
    /** The maximum number of rooms of a floor is this plus the extra per floor index. */
    public static final int ROOM_COUNT_AT_FIRST_FLOOR = 5;
    public static final int ROOMS_ADDED_PER_FLOOR = 2;
    /** The first exit door cell is at a random index from this to the wall length minus the end margin. */
    public static final int EXIT_DOOR_FIRST_INDEX_MINIMUM = 2;
    public static final int EXIT_DOOR_END_MARGIN = 4;
    /** The same for the entry doors of a room that follows a hallway. */
    public static final int ENTRY_DOOR_FIRST_INDEX_MINIMUM = 3;
    public static final int ENTRY_DOOR_END_MARGIN = 5;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private MapGenerationSettings() {
    }
}
