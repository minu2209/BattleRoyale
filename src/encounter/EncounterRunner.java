package encounter;

// --- LIBS ---
import enemy.EnemyGroup;
import java.util.Optional;
import map.Cell;
import map.GridPosition;
import screen.IDangerZoneChecker;

/**
 * Turns a step of the party into a fight when an enemy group is close. When the
 * party wins, the defeated group disappears from the map. It also says which
 * positions are in the zone of a group that still stands, so the map can paint
 * them. It does not know how a fight is played, the FightSession does.
 */
public class EncounterRunner implements IEncounterHandler, IDangerZoneChecker {
    // --- GLOBAL VARS ---
    private final Cell[][] cellGrid;
    private final EncounterDetector encounterDetector;
    private final FightSession fightSession;

    // --- CONSTRUCTORS ---
    /**
     * Creates a runner that works on the given map, with the given detector and
     * fight session.
     */
    public EncounterRunner(Cell[][] cellGrid, EncounterDetector encounterDetector, FightSession fightSession) {
        this.cellGrid = cellGrid;
        this.encounterDetector = encounterDetector;
        this.fightSession = fightSession;
    }

    // --- FUNCS ---
    /**
     * Starts a fight against the group that has the party in its zone, if there is
     * one, and returns how it ended.
     */
    @Override
    public EncounterResult handleStepTo(GridPosition partyPosition) {
        Optional<EnemyGroup> reachingGroup = this.encounterDetector.findGroupReaching(partyPosition);

        if (reachingGroup.isEmpty()) {
            return EncounterResult.NO_ENCOUNTER;
        }

        EnemyGroup enemyGroup = reachingGroup.get();
        EncounterResult fightResult = this.fightSession.fightAgainst(enemyGroup);

        if (fightResult == EncounterResult.PARTY_WON) {
            removeDefeatedGroup(enemyGroup);
        }
        return fightResult;
    }

    /**
     * Returns true if a group that still stands has the position in its zone.
     */
    @Override
    public boolean isInsideDangerZone(GridPosition position) {
        return this.encounterDetector.findGroupReaching(position).isPresent();
    }

    // --- HELPER FUNCS ---
    /**
     * Takes the group off its cell of the map and stops the detector from counting it.
     */
    private void removeDefeatedGroup(EnemyGroup enemyGroup) {
        GridPosition groupPosition = enemyGroup.getPosition();

        this.cellGrid[groupPosition.x()][groupPosition.y()].clearEntity();
        this.encounterDetector.removeGroup(enemyGroup);
    }
}
