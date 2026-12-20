package map.generation;

// --- LIBS ---
import java.util.List;
import helpers.enums.Direction;
import map.GridPosition;

/**
 * Builds the finished hallway from a start and a length that the space checker
 * has already passed. It creates the walls and the floor, and draws nothing.
 */
final class HallwayBuilder {
    // --- GLOBAL VARS ---
    private static final int FLOOR_ROWS_BETWEEN_THE_WALLS = 2;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private HallwayBuilder() {
    }

    // --- FUNCS ---
    /**
     * Builds a hallway of one straight segment. Its floor is the two rows between
     * the walls, as long as the walls.
     */
    static Hallway buildStraightHallway(HallwayStart start, int hallwayLength) {
        WallLine firstWallLine = new WallLine(start.firstWallOrigin(), start.heading(), hallwayLength);
        WallLine secondWallLine = new WallLine(start.secondWallOrigin(), start.heading(), hallwayLength);
        FloorArea floorArea = createFloorArea(start, hallwayLength);
        HallwaySegment segment = new HallwaySegment(firstWallLine, secondWallLine, floorArea, start.heading(),
                start.towardSecondWall());

        return new Hallway(List.of(segment));
    }

    // --- HELPER FUNCS ---
    /**
     * The floor starts on the row beside the first wall, at the start of the walls,
     * and ends on the row beside the second wall, at the end of the walls.
     */
    private static FloorArea createFloorArea(HallwayStart start, int hallwayLength) {
        Direction towardSecondWall = start.towardSecondWall();
        GridPosition nearFirstWall = start.firstWallOrigin().movedBy(towardSecondWall, 1);
        GridPosition beforeSecondWall = start.firstWallOrigin().movedBy(towardSecondWall,
                FLOOR_ROWS_BETWEEN_THE_WALLS);
        GridPosition nearSecondWall = beforeSecondWall.movedBy(start.heading(), hallwayLength - 1);

        return new FloorArea(nearFirstWall, nearSecondWall);
    }
}
