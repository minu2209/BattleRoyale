package screen;

// --- LIBS ---
import map.GridPosition;

/**
 * The part of the map that fits on the screen. It follows a centre position, the
 * player, and never goes past the edge of the map, so it always has the same
 * size and never shows anything outside the grid. If the map is smaller than the
 * screen settings, the viewport shrinks to the map.
 */
public class MapViewport {
    // --- GLOBAL VARS ---
    private final int gridWidth;
    private final int gridHeight;
    private final int widthInCells;
    private final int heightInCells;

    // --- CONSTRUCTORS ---
    public MapViewport(int gridWidth, int gridHeight) {
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.widthInCells = Math.min(ScreenSettings.VIEWPORT_WIDTH_IN_CELLS, gridWidth);
        this.heightInCells = Math.min(ScreenSettings.VIEWPORT_HEIGHT_IN_CELLS, gridHeight);
    }

    // --- FUNCS ---
    /**
     * Returns the x of the leftmost column shown when the viewport is centred on
     * the given position.
     */
    public int findLeftmostColumn(GridPosition center) {
        int columnToCenter = center.x() - this.widthInCells / 2;

        return keepBetween(columnToCenter, 0, this.gridWidth - this.widthInCells);
    }

    /**
     * Returns the y of the lowest row shown when the viewport is centred on the
     * given position.
     */
    public int findLowestRow(GridPosition center) {
        int rowToCenter = center.y() - this.heightInCells / 2;

        return keepBetween(rowToCenter, 0, this.gridHeight - this.heightInCells);
    }

    // --- HELPER FUNCS ---
    private int keepBetween(int value, int lowest, int highest) {
        return Math.max(lowest, Math.min(value, highest));
    }

    // --- GETTERS & SETTERS ---
    public int getWidthInCells() {
        return this.widthInCells;
    }

    public int getHeightInCells() {
        return this.heightInCells;
    }
}
