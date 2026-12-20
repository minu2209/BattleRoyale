package map.generation.checker;

// --- LIBS ---
import java.util.EnumMap;
import java.util.List;
import helpers.enums.Axis;

/**
 * One shape of outline: how its walls are planned from the current lengths, and
 * how a hit on one of them can be fixed.
 */
interface IOutline {
    /**
     * Returns the walls of the outline for the given lengths, in the order they are
     * read.
     */
    List<PlannedWall> planWalls(EnumMap<Axis, Integer> lengths);

    /**
     * Returns what each axis that can fix the hit would give.
     */
    List<AxisFix> measureFixes(WallHit hit, EnumMap<Axis, Integer> lengths);
}
