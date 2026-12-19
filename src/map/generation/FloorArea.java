package map.generation;

// --- LIBS ---
import map.Cell;
import map.Floor;
import map.GridPosition;
import map.MapProblemLog;

/**
 * A rectangle of floor, kept as its two inner corners: the cells inside the
 * walls, and not the wall cells themselves. Which cell is which corner does not
 * matter, the rectangle goes from the lowest x and y to the highest x and y. It
 * only knows how to fill itself, not how its corners were found.
 */
public class FloorArea {
    // --- GLOBAL VARS ---
    private final GridPosition lowestCorner; // lowest columnIndex and lowest rowIndex, both included
    private final GridPosition highestCorner; // highest columnIndex and highest rowIndex, both included

    // --- CONSTRUCTORS ---
    /**
     * Creates the rectangle between two inner corners, both included.
     *
     * @throws IllegalArgumentException if a corner is null
     */
    public FloorArea(GridPosition firstInnerCorner, GridPosition secondInnerCorner) {
        validateConstructorArguments(firstInnerCorner, secondInnerCorner);

        int lowestX = Math.min(firstInnerCorner.x(), secondInnerCorner.x());
        int lowestY = Math.min(firstInnerCorner.y(), secondInnerCorner.y());
        int highestX = Math.max(firstInnerCorner.x(), secondInnerCorner.x());
        int highestY = Math.max(firstInnerCorner.y(), secondInnerCorner.y());

        this.lowestCorner = new GridPosition(lowestX, lowestY);
        this.highestCorner = new GridPosition(highestX, highestY);
    }

    // --- FUNCS ---
    /**
     * Places a floor cell on every cell of the rectangle. It never checks what the
     * cell held before, because the walls and doors are drawn first and the floor
     * only covers the inside of them. The grid is indexed [x][y]. Every cell must
     * be inside the grid, which the space checker has already made sure of.
     */
    public void fill(Cell[][] cellGrid) {
        for (int columnIndex = this.lowestCorner.x(); columnIndex <= this.highestCorner.x(); columnIndex++) {
            for (int rowIndex = this.lowestCorner.y(); rowIndex <= this.highestCorner.y(); rowIndex++) {
                cellGrid[columnIndex][rowIndex] = new Floor();
            }
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Checks the arguments of the constructor. Each wrong one is written to the map
     * log before the exception is thrown.
     */
    private static void validateConstructorArguments(GridPosition firstInnerCorner,
            GridPosition secondInnerCorner) {
        if (firstInnerCorner == null) {
            throw MapProblemLog.logRejectedArgument(FloorArea.class, "No first inner corner was assigned to the floor area");
        }
        if (secondInnerCorner == null) {
            throw MapProblemLog.logRejectedArgument(FloorArea.class,
                    "No second inner corner was assigned to the floor area");
        }
    }

    /**
     * Returns the position at the middle of the floor, rounded down. It is always
     * a floor cell, because the area is a full rectangle.
     */
    public GridPosition findMiddlePosition() {
        int middleX = (this.lowestCorner.x() + this.highestCorner.x()) / 2;
        int middleY = (this.lowestCorner.y() + this.highestCorner.y()) / 2;

        return new GridPosition(middleX, middleY);
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the corner with the lowest x and the lowest y.
     */
    public GridPosition getLowestCorner() {
        return this.lowestCorner;
    }

    /**
     * Returns the corner with the highest x and the highest y.
     */
    public GridPosition getHighestCorner() {
        return this.highestCorner;
    }
}
