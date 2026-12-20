package map.generation;

// --- LIBS ---
import java.util.Optional;
import map.Cell;
import map.MapProblemLog;

/**
 * Generates a whole floor in one call. It has no instances: every function is
 * static. The step by step way (to show every room being added) is the
 * MapGenerator itself.
 */
public final class FloorGenerator {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private FloorGenerator() {
    }

    // --- FUNCS ---
    /**
     * Generates one floor: the first room, and then rooms with hallways until no
     * more fit or the maximum for the floor is reached. Returns an empty answer
     * when the first room fitted nowhere.
     *
     * @throws IllegalArgumentException if the floor index is negative
     */
    public static Optional<GeneratedFloor> generateFloor(int floorIndex) {
        Cell[][] mapGrid = new Cell[MapGenerationSettings.GRID_SIZE][MapGenerationSettings.GRID_SIZE];
        MapGenerator mapGenerator = new MapGenerator(mapGrid, floorIndex);

        boolean wasFirstRoomPlaced = mapGenerator.placeFirstRoom();
        if (!wasFirstRoomPlaced) {
            MapProblemLog.logPlacementFailure(FloorGenerator.class, "The first room fitted nowhere in the grid");
            return Optional.empty();
        }
        addRoomsUntilNoneFits(mapGenerator);

        GeneratedFloor generatedFloor = new GeneratedFloor(mapGrid, mapGenerator.getRooms());
        return Optional.of(generatedFloor);
    }

    // --- HELPER FUNCS ---
    /**
     * Adds one hallway and room after another, until the maximum for the floor is
     * reached or no room has a wall left to build a hallway from.
     */
    private static void addRoomsUntilNoneFits(MapGenerator mapGenerator) {
        boolean wasRoomAdded;

        do {
            wasRoomAdded = mapGenerator.addNextRoom();
        } while (wasRoomAdded);
    }
}
