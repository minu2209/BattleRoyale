package player;

// --- LIBS ---
import helpers.enums.Direction;
import map.Cell;
import map.Door;
import map.GridPosition;

/**
 * Moves the player one cell at a time on the map grid. A step is refused when
 * the target is outside the grid, empty, a wall, or already taken by something
 * else. When a step is done, the player leaves the old cell, takes the new one,
 * and the new cell's listeners are notified. A door opens when it is stepped on.
 */
public class PlayerMover {
    // --- GLOBAL VARS ---
    private static final int CELLS_PER_STEP = 1;
    private final Cell[][] cellGrid;
    private final Player player;

    // --- CONSTRUCTORS ---
    public PlayerMover(Cell[][] cellGrid, Player player) {
        this.cellGrid = cellGrid;
        this.player = player;
    }

    // --- FUNCS ---
    /**
     * Tries to move the player one cell in a direction. Returns true if the
     * player moved, and false if the step was refused and nothing changed.
     */
    public boolean tryMoveInDirection(Direction direction) {
        GridPosition targetPosition = this.player.getPosition().movedBy(direction, CELLS_PER_STEP);

        if (!isInsideGrid(targetPosition)) {
            return false;
        }
        Cell targetCell = this.cellGrid[targetPosition.x()][targetPosition.y()];

        if (!canStepOn(targetCell)) {
            return false;
        }
        moveToCell(targetPosition, targetCell);
        return true;
    }

    // --- HELPER FUNCS ---
    private void moveToCell(GridPosition targetPosition, Cell targetCell) {
        GridPosition oldPosition = this.player.getPosition();
        Cell oldCell = this.cellGrid[oldPosition.x()][oldPosition.y()];

        oldCell.clearEntity();
        targetCell.setEntity(this.player);
        this.player.setPosition(targetPosition);
        openIfDoor(targetCell);
        targetCell.notifyListeners();
    }

    private void openIfDoor(Cell cell) {
        if (cell instanceof Door door) {
            door.open();
        }
    }

    /**
     * An empty position (null) cannot be stepped on, the same as a wall or a
     * cell where something already stands.
     */
    private boolean canStepOn(Cell cell) {
        if (cell == null) {
            return false;
        }
        if (!cell.isWalkable()) {
            return false;
        }
        return !cell.hasEntity();
    }

    private boolean isInsideGrid(GridPosition position) {
        if (!isCoordinateInside(position.x(), this.cellGrid.length)) {
            return false;
        }
        return isCoordinateInside(position.y(), this.cellGrid[0].length);
    }

    private boolean isCoordinateInside(int coordinate, int gridSize) {
        if (coordinate < 0) {
            return false;
        }
        return coordinate < gridSize;
    }
}
