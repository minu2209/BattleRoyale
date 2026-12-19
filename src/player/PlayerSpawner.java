package player;

// --- LIBS ---
import map.Cell;
import map.GridPosition;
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
        GridPosition middlePosition = room.getFloorArea().findMiddlePosition();
        Player player = new Player(middlePosition);

        cellGrid[middlePosition.x()][middlePosition.y()].setEntity(player);
        return player;
    }
}
