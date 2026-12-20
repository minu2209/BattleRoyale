package map.generation;

// --- LIBS ---
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import helpers.enums.Axis;
import helpers.enums.Direction;
import map.GridPosition;
import map.MapProblemLog;

/**
 * A room: four walls and the floor inside them. It is created only after the
 * space checker passed its lengths, so nothing is checked again here. Its first
 * wall is the entry wall, and the walls follow the Direction cycle, stepping 5
 * positions each time, the same as the checker does.
 */
public class Room {
    // --- GLOBAL VARS ---
    private static final int WALL_COUNT = 4;
    private static final int DIRECTION_INDEX_INCREASE = 5;
    private static final int FLOOR_MARGIN = 1; // the floor starts 1 cell inside the walls
    private final List<WallLine> wallLines;
    private final FloorArea floorArea;
    private final Axis entryAxis; // the axis the entry wall runs along, NONE for the first room

    // --- CONSTRUCTORS ---
    /**
     * Creates the four walls from the origin of the first wall, and the floor
     * between them.
     *
     * @throws IllegalArgumentException if an argument is null, or a length is
     *                                  missing for X or Y
     */
    public Room(GridPosition firstWallOrigin, Direction firstDirection, EnumMap<Axis, Integer> lengths,
            Axis entryAxis) {
        validateConstructorArguments(firstWallOrigin, firstDirection, lengths, entryAxis);

        this.wallLines = buildWallLines(firstWallOrigin, firstDirection, lengths);
        this.floorArea = createFloorArea();
        this.entryAxis = entryAxis;
    }

    // --- FUNCS ---
    /**
     * Returns the walls that are in the given state, in the order they were built.
     */
    public List<WallLine> findWallLinesWithState(WallState state) {
        List<WallLine> foundWallLines = new ArrayList<>();

        for (WallLine currentWallLine : this.wallLines) {
            if (currentWallLine.getState() == state) {
                foundWallLines.add(currentWallLine);
            }
        }
        return foundWallLines;
    }

    // --- HELPER FUNCS ---
    /**
     * Builds the four walls one after the other, each one starting where the
     * previous one ends, turning along the Direction cycle.
     */
    private static List<WallLine> buildWallLines(GridPosition firstWallOrigin, Direction firstDirection,
            EnumMap<Axis, Integer> lengths) {
        List<WallLine> builtWallLines = new ArrayList<>();
        GridPosition wallOrigin = firstWallOrigin;

        for (int wallNumber = 0; wallNumber < WALL_COUNT; wallNumber++) {
            int directionIndex = wallNumber * DIRECTION_INDEX_INCREASE;
            Direction wallDirection = firstDirection.getDirectionAheadInCycle(directionIndex);
            int wallLength = lengths.get(wallDirection.getAxis());
            WallLine builtWallLine = new WallLine(wallOrigin, wallDirection, wallLength);

            builtWallLines.add(builtWallLine);
            wallOrigin = builtWallLine.getHead();
        }
        return builtWallLines;
    }

    /**
     * Makes the floor from the start of the first wall and the end of the second
     * wall, which are opposite corners, shrunk by the floor margin on each side.
     */
    private FloorArea createFloorArea() {
        GridPosition firstCorner = this.wallLines.get(0).getTail();
        GridPosition oppositeCorner = this.wallLines.get(1).getHead();

        return FloorArea.insideTheWalls(firstCorner, oppositeCorner, FLOOR_MARGIN);
    }

    /**
     * Checks the arguments of the constructor. Each wrong one is written to the map
     * log before the exception is thrown.
     */
    private static void validateConstructorArguments(GridPosition firstWallOrigin, Direction firstDirection,
            EnumMap<Axis, Integer> lengths, Axis entryAxis) {
        if (firstWallOrigin == null) {
            throw MapProblemLog.logRejectedArgument(Room.class, "No origin was assigned to the room");
        }
        if (firstDirection == null) {
            throw MapProblemLog.logRejectedArgument(Room.class, "No first direction was assigned to the room");
        }
        if (entryAxis == null) {
            throw MapProblemLog.logRejectedArgument(Room.class, "No entry axis was assigned to the room");
        }
        if (lengths == null) {
            throw MapProblemLog.logRejectedArgument(Room.class, "No lengths were assigned to the room");
        }
        if (!lengths.containsKey(Axis.X)) {
            throw MapProblemLog.logRejectedArgument(Room.class, "No X length was assigned to the room");
        }
        if (!lengths.containsKey(Axis.Y)) {
            throw MapProblemLog.logRejectedArgument(Room.class, "No Y length was assigned to the room");
        }
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the four walls, the entry wall first. The list cannot be changed.
     */
    public List<WallLine> getWallLines() {
        return Collections.unmodifiableList(this.wallLines);
    }

    /**
     * Returns the entry wall, which is the first wall.
     */
    public WallLine getEntryWallLine() {
        return this.wallLines.get(0);
    }

    /**
     * Returns the floor inside the walls.
     */
    public FloorArea getFloorArea() {
        return this.floorArea;
    }

    /**
     * Returns the axis the entry wall runs along, NONE for the first room.
     */
    public Axis getEntryAxis() {
        return this.entryAxis;
    }
}
