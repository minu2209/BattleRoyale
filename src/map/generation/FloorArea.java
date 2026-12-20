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
        validateCornerArguments(firstInnerCorner, secondInnerCorner);

        this.lowestCorner = findLowestCorner(firstInnerCorner, secondInnerCorner);
        this.highestCorner = findHighestCorner(firstInnerCorner, secondInnerCorner);
    }

    // --- FUNCS ---
    /**
     * Creates the floor that fits inside the walls of a rectangle, from two of
     * its opposite wall corners: the rectangle shrunk by the margin on each side.
     *
     * @throws IllegalArgumentException if a corner is null
     */
    public static FloorArea insideTheWalls(GridPosition firstWallCorner, GridPosition oppositeWallCorner,
            int margin) {
        validateCornerArguments(firstWallCorner, oppositeWallCorner);

        GridPosition lowestWallCorner = findLowestCorner(firstWallCorner, oppositeWallCorner);
        GridPosition highestWallCorner = findHighestCorner(firstWallCorner, oppositeWallCorner);
        GridPosition lowestInnerCorner = new GridPosition(lowestWallCorner.x() + margin, lowestWallCorner.y() + margin);
        GridPosition highestInnerCorner = new GridPosition(highestWallCorner.x() - margin,
                highestWallCorner.y() - margin);

        return new FloorArea(lowestInnerCorner, highestInnerCorner);
    }

    /**
     * Places a floor cell on every cell of the rectangle. It never checks what the
     * cell held before, because the walls and doors are drawn first and the floor
     * only covers the inside of them. The grid is indexed [x][y]. Every cell must
     * be inside the grid, which the space checker has already made sure of.
     */
    public void fill(Cell[][] mapGrid) {
        int firstColumnIndex = this.lowestCorner.x();
        int lastColumnIndex = this.highestCorner.x();
        int firstRowIndex = this.lowestCorner.y();
        int lastRowIndex = this.highestCorner.y();

        for (int columnIndex = firstColumnIndex; columnIndex <= lastColumnIndex; columnIndex++) {
            for (int rowIndex = firstRowIndex; rowIndex <= lastRowIndex; rowIndex++) {
                mapGrid[columnIndex][rowIndex] = new Floor();
            }
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Checks the two corners. Each wrong one is written to the map log before the
     * exception is thrown.
     */
    private static void validateCornerArguments(GridPosition firstCorner, GridPosition secondCorner) {
        if (firstCorner == null) {
            throw MapProblemLog.logRejectedArgument(FloorArea.class, "No first corner was assigned to the floor area");
        }
        if (secondCorner == null) {
            throw MapProblemLog.logRejectedArgument(FloorArea.class, "No second corner was assigned to the floor area");
        }
    }

    /**
     * Returns the corner with the lowest x and the lowest y of the two given ones.
     */
    private static GridPosition findLowestCorner(GridPosition firstCorner, GridPosition secondCorner) {
        int lowestX = Math.min(firstCorner.x(), secondCorner.x());
        int lowestY = Math.min(firstCorner.y(), secondCorner.y());

        return new GridPosition(lowestX, lowestY);
    }

    /**
     * Returns the corner with the highest x and the highest y of the two given ones.
     */
    private static GridPosition findHighestCorner(GridPosition firstCorner, GridPosition secondCorner) {
        int highestX = Math.max(firstCorner.x(), secondCorner.x());
        int highestY = Math.max(firstCorner.y(), secondCorner.y());

        return new GridPosition(highestX, highestY);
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
