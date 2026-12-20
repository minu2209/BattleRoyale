package map.generation;

// --- LIBS ---
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import map.Cell;
import map.MapProblemLog;

/**
 * Grows the map of one floor, room by room. The first room goes in with
 * placeFirstRoom, and every call of addNextRoom adds a hallway and the room at its
 * end, drawing them into the grid. The maximum number of rooms is 5 plus 2 times
 * the floor index. Rooms are tried from the oldest to the newest, and a hallway
 * that does not fit marks its wall FAILED and tries another free wall.
 */
public class MapGenerator {
    // --- GLOBAL VARS ---
    private final StructureFactory structureFactory;
    private final StructureDrawer structureDrawer;
    private final List<Room> rooms = new ArrayList<>();
    private final int maximumRoomCount;

    // --- CONSTRUCTORS ---
    /**
     * Creates a generator that writes into the given grid.
     *
     * @throws IllegalArgumentException if the grid is null or the floor index is
     *                                  negative
     */
    public MapGenerator(Cell[][] mapGrid, int floorIndex) {
        if (mapGrid == null) {
            throw MapProblemLog.logRejectedArgument(MapGenerator.class, "No grid was assigned to the map generator");
        }
        if (floorIndex < 0) {
            throw MapProblemLog.logRejectedArgument(MapGenerator.class,
                    "The floor index cannot be negative, but it was " + floorIndex);
        }

        this.structureFactory = new StructureFactory(mapGrid);
        this.structureDrawer = new StructureDrawer(mapGrid);

        int roomsAddedByTheFloorIndex = MapGenerationSettings.ROOMS_ADDED_PER_FLOOR * floorIndex;
        this.maximumRoomCount = MapGenerationSettings.ROOM_COUNT_AT_FIRST_FLOOR + roomsAddedByTheFloorIndex;
    }

    // --- FUNCS ---
    /**
     * Places and draws the first room. Returns false when it fitted nowhere.
     */
    public boolean placeFirstRoom() {
        Room firstRoom = this.structureFactory.createFirstRoom();
        if (firstRoom == null) {
            return false;
        }

        this.structureDrawer.drawWallsThenDoorsThenFloors(firstRoom.getWallLines(),
                List.of(firstRoom.getFloorArea()));
        this.rooms.add(firstRoom);
        return true;
    }

    /**
     * Adds one hallway and one room. Returns false when the maximum is reached or
     * no room has a free wall left from which a hallway can generate.
     */
    public boolean addNextRoom() {
        if (this.rooms.size() >= this.maximumRoomCount) {
            return false;
        }

        for (Room existingRoom : this.rooms) {
            Room addedRoom = tryToAddRoomFrom(existingRoom);
            if (addedRoom != null) {
                this.rooms.add(addedRoom);
                return true;
            }
        }
        return false;
    }

    // --- HELPER FUNCS ---
    /**
     * Tries the free walls of an existing room in random order until a hallway and
     * a room fit. Returns the new room, drawn, or null when no free wall worked.
     */
    private Room tryToAddRoomFrom(Room existingRoom) {
        List<WallLine> freeWallLines = new ArrayList<>(existingRoom.findWallLinesWithState(WallState.NONE));

        while (!freeWallLines.isEmpty()) {
            int lastFreeWallIndex = freeWallLines.size() - 1;
            int exitWallIndex = RandomInRange.pickBetweenInclusive(0, lastFreeWallIndex);
            WallLine exitWall = freeWallLines.remove(exitWallIndex); // removed so a failed wall is not picked again
            HallwayAndRoom hallwayAndRoom = this.structureFactory.createHallwayAndRoom(exitWall);

            if (hallwayAndRoom != null) {
                drawHallwayAndRoom(exitWall, hallwayAndRoom);
                return hallwayAndRoom.room();
            }
        }
        return null;
    }

    /**
     * Draws the exit wall again, so its new doors appear, with the hallway and the
     * room, all together.
     */
    private void drawHallwayAndRoom(WallLine exitWall, HallwayAndRoom hallwayAndRoom) {
        List<WallLine> wallLines = new ArrayList<>();
        wallLines.add(exitWall);
        wallLines.addAll(hallwayAndRoom.hallway().getWallLines());
        wallLines.addAll(hallwayAndRoom.room().getWallLines());

        List<FloorArea> floorAreas = new ArrayList<>(hallwayAndRoom.hallway().getFloorAreas());
        floorAreas.add(hallwayAndRoom.room().getFloorArea());

        this.structureDrawer.drawWallsThenDoorsThenFloors(wallLines, floorAreas);
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the rooms placed so far, the oldest first. The list cannot be changed.
     */
    public List<Room> getRooms() {
        return Collections.unmodifiableList(this.rooms);
    }
}
