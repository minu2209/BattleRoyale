package map.generation;

// --- LIBS ---
import map.Cell;
import map.GridPosition;
import map.MapProblemLog;
import map.generation.checker.FreeSpaceChecker;

/**
 * Creates the structures of the map. It has two public methods: the first room,
 * and a hallway with the room at its end, where all the retries happen. It only
 * reads the grid and never draws, so a hallway and its room are drawn only when
 * both exist.
 */
public class StructureFactory {
    // --- GLOBAL VARS ---
    private final FirstRoomPlacer firstRoomPlacer;
    private final HallwayRoomPlanner hallwayRoomPlanner;
    private final LengthGenerator hallwayLengthGenerator = new LengthGenerator(
            MapGenerationSettings.HALLWAY_MINIMUM_LENGTH, MapGenerationSettings.HALLWAY_MAXIMUM_LENGTH);

    // --- CONSTRUCTORS ---
    /**
     * Creates a factory that reads the given grid.
     *
     * @throws IllegalArgumentException if the grid is null
     */
    public StructureFactory(Cell[][] cellGrid) {
        if (cellGrid == null) {
            throw MapProblemLog.logRejectedArgument(StructureFactory.class, "No grid was assigned to the factory");
        }
        FreeSpaceChecker freeSpaceChecker = new FreeSpaceChecker(cellGrid);

        this.firstRoomPlacer = new FirstRoomPlacer(freeSpaceChecker);
        this.hallwayRoomPlanner = new HallwayRoomPlanner(freeSpaceChecker);
    }

    // --- FUNCS ---
    /**
     * Returns the first room, or null when it did not fit anywhere.
     */
    public Room createFirstRoom() {
        return this.firstRoomPlacer.placeFirstRoom();
    }

    /**
     * Returns a hallway leaving the exit wall and the room at its end. On success
     * the exit wall and the new room's entry wall get their doors and the state
     * HAS_DOORS. When nothing fits it returns null and the exit wall becomes
     * FAILED.
     *
     * @throws IllegalArgumentException if the exit wall is null
     */
    public HallwayAndRoom createHallwayAndRoom(WallLine exitWall) {
        if (exitWall == null) {
            throw MapProblemLog.logRejectedArgument(StructureFactory.class, "No exit wall was assigned to the factory");
        }

        GridPosition firstExitDoorCell = pickFirstExitDoorCell(exitWall);
        HallwayStart start = HallwayStart.fromExitDoors(exitWall, firstExitDoorCell);
        int firstHallwayLength = this.hallwayLengthGenerator.pickRandomEvenLength();
        HallwayRoomPlan plan = this.hallwayRoomPlanner.plan(start, firstHallwayLength);

        if (plan == null) {
            exitWall.setState(WallState.FAILED);
            return null;
        }
        Hallway hallway = HallwayBuilder.buildStraightHallway(start, plan.hallwayLength());
        Room room = new Room(plan.roomOrigin(), plan.roomFirstDirection(), plan.roomLengths(),
                plan.roomFirstDirection().getAxis());

        giveDoorsTo(exitWall, firstExitDoorCell);
        giveDoorsTo(room.getEntryWallLine(), plan.firstEntryDoorCell());
        return new HallwayAndRoom(hallway, room);
    }

    // --- HELPER FUNCS ---
    /**
     * Picks the first door cell of the exit wall: a random index from the minimum
     * to the wall length minus the end margin, so the doors are never in a corner.
     */
    private GridPosition pickFirstExitDoorCell(WallLine exitWall) {
        int highestIndex = exitWall.getLength() - MapGenerationSettings.EXIT_DOOR_END_MARGIN;
        int doorIndex = RandomInRange.pickBetweenInclusive(MapGenerationSettings.EXIT_DOOR_FIRST_INDEX_MINIMUM,
                highestIndex);

        return exitWall.getTail().movedBy(exitWall.getDirection(), doorIndex);
    }

    /**
     * Places the doors of the wall line, starting at the first door cell.
     */
    private void giveDoorsTo(WallLine wallLine, GridPosition firstDoorCell) {
        wallLine.setDoorOrigin(firstDoorCell);
        wallLine.setState(WallState.HAS_DOORS);
    }
}
