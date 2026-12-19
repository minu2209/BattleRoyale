package encounter;

// --- LIBS ---
import map.GridPosition;

/**
 * Decides what happens when the party stops on a position of the map. The walk
 * does not know whether it means a fight, a chest or nothing: it only asks and
 * reacts to the result.
 */
@FunctionalInterface
public interface IEncounterHandler {
    /**
     * Called after every step of the party, with the position it stands on now.
     */
    EncounterResult handleStepTo(GridPosition partyPosition);
}
