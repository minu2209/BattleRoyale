package map.generation;

// --- LIBS ---
import java.util.List;
import map.Cell;
import map.MapProblemLog;

/**
 * Writes finished walls, doors and floors into the grid. It is the only class
 * that asks WallLine and FloorArea to draw. It never checks the grid, because the
 * space checker has already made sure every cell is free, so nothing is erased.
 * A hallway and its room are handed over together, so none of them is drawn
 * unless both passed their checks.
 */
public class StructureDrawer {
    // --- GLOBAL VARS ---
    private final Cell[][] mapGrid; // indexed [x][y]

    // --- CONSTRUCTORS ---
    /**
     * Creates a drawer that writes into the given grid.
     *
     * @throws IllegalArgumentException if the grid is null
     */
    public StructureDrawer(Cell[][] mapGrid) {
        if (mapGrid == null) {
            throw MapProblemLog.logRejectedArgument(StructureDrawer.class, "No grid was assigned to the structure drawer");
        }
        this.mapGrid = mapGrid;
    }

    // --- FUNCS ---
    /**
     * Draws every wall first, then every door, then every floor. The doors come
     * after all the walls because a wall drawn later would replace a door, and the
     * floors come last because they only cover the inside of the walls.
     *
     * @throws IllegalArgumentException if a list is null
     */
    public void drawWallsThenDoorsThenFloors(List<WallLine> wallLines, List<FloorArea> floorAreas) {
        validateDrawArguments(wallLines, floorAreas);

        for (WallLine currentWallLine : wallLines) {
            currentWallLine.draw(this.mapGrid);
        }
        for (WallLine currentWallLine : wallLines) {
            currentWallLine.drawDoors(this.mapGrid);
        }
        for (FloorArea currentFloorArea : floorAreas) {
            currentFloorArea.fill(this.mapGrid);
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Checks the arguments of the draw. Each wrong one is written to the map log
     * before the exception is thrown.
     */
    private static void validateDrawArguments(List<WallLine> wallLines, List<FloorArea> floorAreas) {
        if (wallLines == null) {
            throw MapProblemLog.logRejectedArgument(StructureDrawer.class, "No wall lines were assigned to the draw");
        }
        if (floorAreas == null) {
            throw MapProblemLog.logRejectedArgument(StructureDrawer.class, "No floor areas were assigned to the draw");
        }
    }
}
