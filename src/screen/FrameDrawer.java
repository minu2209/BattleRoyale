package screen;

// --- LIBS ---
import helpers.ansi.ANSI_Control;
import helpers.ansi.ANSI_Screen;
import helpers.ansi.BackgroundColor;
import helpers.ansi.GlyphFormat;
import map.Cell;
import map.GridPosition;

/**
 * Builds the text of one frame: the part of the map around a centre position,
 * the highest y first because y points up. It only reads the grid, and asks each
 * cell for what it shows (getVisibleFormat), so it does not know what a wall, a
 * door or a player is. It builds text and does not print it.
 * <p>
 * With ANSI codes on, every cell gets its colours. With them off (consoles that
 * do not understand ANSI, like the one of Eclipse) only the glyphs are written.
 */
public class FrameDrawer {
    // --- GLOBAL VARS ---
    private static final String EMPTY_CELL_GLYPH = " ";
    private final Cell[][] cellGrid;
    private final MapViewport viewport;
    private final boolean useAnsiCodes;
    private final IDangerZoneChecker dangerZoneChecker;

    // --- CONSTRUCTORS ---
    /**
     * Creates a drawer for the map in the grid, with ANSI colours or without them.
     * With colours, the walkable cells that the checker says are in a danger zone
     * are painted with the danger background.
     */
    public FrameDrawer(Cell[][] cellGrid, boolean useAnsiCodes, IDangerZoneChecker dangerZoneChecker) {
        this.cellGrid = cellGrid;
        this.useAnsiCodes = useAnsiCodes;
        this.dangerZoneChecker = dangerZoneChecker;
        this.viewport = new MapViewport(cellGrid.length, cellGrid[0].length);
    }

    // --- FUNCS ---
    /**
     * Returns the text of the map around the centre position, one line per row of
     * cells, each line ending with a line break.
     */
    public String buildFrame(GridPosition center) {
        int leftmostColumn = this.viewport.findLeftmostColumn(center);
        int lowestRow = this.viewport.findLowestRow(center);
        int rightEdge = leftmostColumn + this.viewport.getWidthInCells();
        int highestRow = lowestRow + this.viewport.getHeightInCells() - 1;
        StringBuilder frame = new StringBuilder();

        for (int rowIndex = highestRow; rowIndex >= lowestRow; rowIndex--) {
            for (int columnIndex = leftmostColumn; columnIndex < rightEdge; columnIndex++) {
                GridPosition cellPosition = new GridPosition(columnIndex, rowIndex);
                frame.append(buildCellText(this.cellGrid[columnIndex][rowIndex], cellPosition));
            }
            frame.append(findLineEnd());
        }
        return frame.toString();
    }

    // --- HELPER FUNCS ---
    /**
     * An empty position (null) is drawn as a blank cell.
     */
    private String buildCellText(Cell cell, GridPosition position) {
        if (cell == null) {
            return EMPTY_CELL_GLYPH + ScreenSettings.CELL_SEPARATOR;
        }
        GlyphFormat visibleFormat = cell.getVisibleFormat();

        if (!this.useAnsiCodes) {
            return visibleFormat.getGlyph() + ScreenSettings.CELL_SEPARATOR;
        }
        return buildColouredCellText(cell, position, visibleFormat);
    }

    /**
     * The separator is inside the colours too, so the background has no gaps
     * between two cells.
     */
    private String buildColouredCellText(Cell cell, GridPosition position, GlyphFormat visibleFormat) {
        String backgroundSequence = findBackgroundSequence(cell, position);

        return backgroundSequence + visibleFormat.getEscapeSequence() + visibleFormat.getGlyph()
                + ScreenSettings.CELL_SEPARATOR + ANSI_Control.RESET;
    }

    /**
     * Returns the ANSI sequence of the background of the cell: the danger one if
     * the cell is in a danger zone, its own if it has one, or nothing.
     */
    private String findBackgroundSequence(Cell cell, GridPosition position) {
        if (isInDangerZone(cell, position)) {
            return ScreenSettings.DANGER_ZONE_BACKGROUND.getEscapeSequence();
        }
        BackgroundColor backgroundColor = cell.getBackgroundColor();

        if (backgroundColor == null) {
            return "";
        }
        return backgroundColor.getEscapeSequence();
    }

    /**
     * Only a cell the party can walk on is painted: a wall inside the zone is not
     * a place where the party can be seen.
     */
    private boolean isInDangerZone(Cell cell, GridPosition position) {
        if (!cell.isWalkable()) {
            return false;
        }
        return this.dangerZoneChecker.isInsideDangerZone(position);
    }

    /**
     * With ANSI codes on, a line also erases whatever the previous frame left to
     * its right.
     */
    private String findLineEnd() {
        if (!this.useAnsiCodes) {
            return ScreenSettings.LINE_BREAK;
        }
        return ANSI_Screen.ERASE_LINE + ScreenSettings.LINE_BREAK;
    }
}
