package player;

// --- LIBS ---
import map.Cell;
import map.GridPosition;
import map.generation.FloorArea;
import map.generation.Room;

/**
 * Puts a new player on the map. It has no instances: every function is static.
 */
public final class PlayerSpawner {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private PlayerSpawner() {
    }

    // --- FUNCS ---
    /**
     * Creates a player and puts it on the floor cell at the middle of a room. The
     * middle is always floor, because the floor area of a room is a full
     * rectangle.
     */
    public static Player spawnInMiddleOfRoom(Cell[][] cellGrid, Room room) {
        FloorArea floorArea = room.getFloorArea();
        GridPosition lowestCorner = floorArea.getLowestCorner();
        GridPosition highestCorner = floorArea.getHighestCorner();
        int middleX = (lowestCorner.x() + highestCorner.x()) / 2;
        int middleY = (lowestCorner.y() + highestCorner.y()) / 2;

        Player player = new Player(new GridPosition(middleX, middleY));
        cellGrid[middleX][middleY].setEntity(player);
        return player;
    }
}
