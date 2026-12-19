package map.generation;

// --- LIBS ---
import helpers.enums.Direction;
import map.Cell;
import map.Door;
import map.GridPosition;
import map.MapProblemLog;
import map.Wall;

/**
 * A straight line of wall cells: one side of a room or one side of a hallway. It
 * is mostly data. Where it is and how long it is cannot change, but its state
 * and its door origin are set later by whoever builds the map. It is not the
 * Wall cell, which is one single cell.
 */
public class WallLine {
    // --- GLOBAL VARS ---
    private static final int DOOR_WIDTH = 2; // number of door cells side by side, the same as a hallway
    private final GridPosition tail; // first cell
    private final GridPosition head; // last cell
    private final Direction direction; // the direction the wall is built in
    private final int length; // number of cells, both ends counted
    private WallState state = WallState.NONE;
    private GridPosition doorOrigin; // first door cell, null while it has no doors

    // --- CONSTRUCTORS ---
    /**
     * Creates a wall that starts at the tail and is built in the given direction.
     * The head is the last of the length cells, so a wall of length 8 has its
     * head 7 cells after its tail. The length is not checked against the map: the
     * space checker does that before any WallLine is created.
     *
     * @throws IllegalArgumentException if the tail or the direction is null, or
     *                                  the length is less than 1
     */
    public WallLine(GridPosition tail, Direction direction, int length) {
        WallLineArgumentValidator.validateConstructorArguments(tail, direction, length);

        this.tail = tail;
        this.direction = direction;
        this.length = length;
        this.head = tail.movedBy(direction, length - 1);
    }

    // --- FUNCS ---
    /**
     * Places a wall cell on every cell of this wall, from the tail to the head.
     * It never checks whether a cell already holds a wall, because a wall over a
     * wall changes nothing. The grid is indexed [x][y]. Every cell must be inside
     * the grid, which the space checker has already made sure of.
     */
    public void draw(Cell[][] cellGrid) {
        GridPosition currentPosition = this.tail;

        for (int cellNumber = 0; cellNumber < this.length; cellNumber++) {
            cellGrid[currentPosition.x()][currentPosition.y()] = new Wall();
            currentPosition = currentPosition.movedBy(this.direction, 1);
        }
    }

    /**
     * Places the door cells of this wall over its wall cells, starting at the door
     * origin and going on in the direction of the wall. It does nothing while the
     * wall has no doors. The drawer calls it after every wall is drawn, because a
     * wall drawn later would replace a door.
     */
    public void drawDoors(Cell[][] cellGrid) {
        if (this.doorOrigin == null) { // Guard clause for a wall with no doors
            return;
        }

        GridPosition currentPosition = this.doorOrigin;

        for (int doorNumber = 0; doorNumber < DOOR_WIDTH; doorNumber++) {
            cellGrid[currentPosition.x()][currentPosition.y()] = new Door();
            currentPosition = currentPosition.movedBy(this.direction, 1);
        }
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the first cell of the wall.
     */
    public GridPosition getTail() {
        return this.tail;
    }

    /**
     * Returns the last cell of the wall.
     */
    public GridPosition getHead() {
        return this.head;
    }

    /**
     * Returns the direction the wall is built in.
     */
    public Direction getDirection() {
        return this.direction;
    }

    /**
     * Returns the number of cells of the wall, both ends counted.
     */
    public int getLength() {
        return this.length;
    }

    /**
     * Returns what this wall is used for.
     */
    public WallState getState() {
        return this.state;
    }

    /**
     * Returns the first cell of the door pair, or null while the wall has no
     * doors.
     */
    public GridPosition getDoorOrigin() {
        return this.doorOrigin;
    }

    /**
     * Sets what this wall is used for.
     *
     * @throws IllegalArgumentException if the state is null
     */
    public void setState(WallState state) {
        if (state == null) {
            throw MapProblemLog.logRejectedArgument(WallLine.class, "No state was assigned to the wall line");
        }
        this.state = state;
    }

    /**
     * Sets the first cell of the door pair.
     */
    public void setDoorOrigin(GridPosition doorOrigin) {
        this.doorOrigin = doorOrigin;
    }
}
