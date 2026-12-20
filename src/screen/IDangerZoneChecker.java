package screen;

// --- LIBS ---
import map.GridPosition;

/**
 * Says whether a position of the map is inside the zone of an enemy group, so
 * the map can paint it. The screen does not know what the enemies are or how
 * big their zone is.
 */
public interface IDangerZoneChecker {
    /**
     * Returns true if the position is inside the zone of a group that still stands.
     */
    boolean isInsideDangerZone(GridPosition position);
}
