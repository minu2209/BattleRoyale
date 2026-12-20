package map.generation.checker;

// --- LIBS ---
import java.util.List;
import map.Cell;
import map.GridPosition;

/**
 * Reads the grid and never changes it. A cell is free when it is inside the grid
 * and the grid holds null there. A position outside the grid counts as a hit, the
 * same as a cell that is not free.
 */
class FreeCellReader {
    // --- GLOBAL VARS ---
    private final Cell[][] grid; // read only, indexed [x][y]

    // --- CONSTRUCTORS ---
    /**
     * Creates a reader over the given grid of cells.
     */
    FreeCellReader(Cell[][] grid) {
        this.grid = grid;
    }

    // --- FUNCS ---
    /**
     * Returns true if the position is inside the grid and holds no cell.
     */
    boolean isCellFree(GridPosition position) {
        if (!isInsideGrid(position)) {
            return false;
        }
        return this.grid[position.x()][position.y()] == null;
    }

    /**
     * Reads the walls in order and returns the first hit, or null when every wall
     * is free.
     */
    WallHit findFirstHit(List<PlannedWall> walls) {
        for (int wallIndex = 0; wallIndex < walls.size(); wallIndex++) {
            PlannedWall wall = walls.get(wallIndex);
            GridPosition hitCell = findFirstOccupiedCell(wall);
            if (hitCell != null) {
                return new WallHit(hitCell, wallIndex + 1, wall);
            }
        }

        return null;
    }

    // --- HELPER FUNCS ---
    /**
     * Reads every 2nd cell of a wall and returns the first that is not free, or
     * null. A wall that reads its first cell starts at cell 0, any other starts at
     * its 2nd cell, because its first cell is the last of the previous wall. The
     * last cell is always read, also when the length is odd.
     */
    private GridPosition findFirstOccupiedCell(PlannedWall wall) {
        if (wall.readsFirstCell()) {
            GridPosition firstCell = wall.origin();
            if (!isCellFree(firstCell)) {
                return firstCell;
            }
        }

        for (int cellIndex = 1; cellIndex < wall.length(); cellIndex += 2) {
            GridPosition cell = wall.origin().movedBy(wall.direction(), cellIndex);
            if (!isCellFree(cell)) {
                return cell;
            }
        }

        return findOccupiedLastCellOfOddLength(wall);
    }

    /**
     * The sweep over every 2nd cell ends on the last cell only when the length is
     * even. For an odd length the last cell is at an even index, so it is read
     * here.
     */
    private GridPosition findOccupiedLastCellOfOddLength(PlannedWall wall) {
        int lastIndex = wall.length() - 1;
        boolean isLastIndexOdd = lastIndex % 2 == 1;
        if (isLastIndexOdd) {
            return null;
        }
        if (lastIndex == 0) {
            return null;
        }

        GridPosition lastCell = wall.lastCell();
        if (isCellFree(lastCell)) {
            return null;
        }
        return lastCell;
    }

    /**
     * Returns true if the position is inside the grid.
     */
    private boolean isInsideGrid(GridPosition position) {
        int columnIndex = position.x();
        int rowIndex = position.y();

        boolean isXInsideGrid = isIndexInside(columnIndex, this.grid.length);
        if (!isXInsideGrid) {
            return false;
        }
        return isIndexInside(rowIndex, this.grid[columnIndex].length);
    }

    /**
     * Returns true if an index is from 0 up to, but not including, the size.
     */
    private boolean isIndexInside(int index, int size) {
        if (index < 0) {
            return false;
        }
        return index < size;
    }
}
