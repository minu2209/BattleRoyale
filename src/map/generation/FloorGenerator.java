package map.generation;

// --- LIBS ---
import java.util.Optional;
import map.Cell;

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
        Cell[][] cellGrid = new Cell[MapGenerationSettings.GRID_SIZE][MapGenerationSettings.GRID_SIZE];
        MapGenerator mapGenerator = new MapGenerator(cellGrid, floorIndex);

        if (!mapGenerator.placeFirstRoom()) {
            return Optional.empty();
        }
        while (mapGenerator.addNextRoom()) {
            // Each call adds one hallway and room, until no more fit or the limit is reached.
        }
        return Optional.of(new GeneratedFloor(cellGrid, mapGenerator.getRooms()));
    }
}
